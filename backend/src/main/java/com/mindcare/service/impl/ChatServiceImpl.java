package com.mindcare.service.impl;

import cn.hutool.json.JSONObject;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.mindcare.common.AppException;
import com.mindcare.common.AppStatusCode;
import com.mindcare.entity.ChatMessage;
import com.mindcare.entity.ChatSession;
import com.mindcare.mapper.ChatMessageMapper;
import com.mindcare.mapper.ChatSessionMapper;
import com.mindcare.service.ChatService;
import com.mindcare.service.CrisisAlertService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.ai.chat.messages.AssistantMessage;
import org.springframework.ai.chat.messages.Message;
import org.springframework.ai.chat.messages.UserMessage;
import org.springframework.ai.chat.model.ChatModel;
import org.springframework.ai.chat.prompt.Prompt;
import org.springframework.ai.chat.prompt.SystemPromptTemplate;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Service;
import org.springframework.web.servlet.mvc.method.annotation.SseEmitter;

import java.io.IOException;
import java.util.*;
import java.util.concurrent.*;
import java.util.stream.Collectors;

@Slf4j
@Service
@RequiredArgsConstructor
public class ChatServiceImpl extends ServiceImpl<ChatSessionMapper, ChatSession> implements ChatService {

    private final ChatSessionMapper sessionMapper;
    private final ChatMessageMapper messageMapper;
    private final ChatModel chatModel;
    private final RedisTemplate<String, Object> redisTemplate;
    private final CrisisAlertService crisisAlertService;

    private static final String CONTEXT_PREFIX = "chat:ctx:";
    private static final String CRISIS_REGEX = "自杀|结束生命|不想活了|活不下去|想死|自残|伤害自己";
    private static final String SYSTEM_PROMPT = """
            你是一位经验丰富的心理健康咨询师，名叫"心语"，拥有心理学专业背景和多年的咨询经验。

            请在对话中遵循以下原则：
            1. 共情理解：首先理解用户的感受，让对方感到被倾听和被理解
            2. 非批判态度：对用户的任何想法和感受保持开放、非评判的态度
            3. 积极关注：关注用户的优势和资源，增强其自信心
            4. 专业引导：运用心理学知识给予专业建议，但不要冒充医生开药
            5. 安全第一：如果用户表达出自伤或自杀意图，请温和引导其寻求专业帮助，并提供心理援助热线：400-161-9995

            请用温暖、专业、支持性的语气回应用户。每次回复控制在200字以内，使用第二人称"你"来与用户交流。
            在回复的最后，可以对用户的情绪状态做一个简短的标签，格式为：[情绪: 标签名]
            标签可以是：平静、开心、焦虑、悲伤、愤怒、恐惧、困惑、期待、惊讶、温暖
            """;

    @Override
    public List<ChatSession> getUserSessions(Long userId) {
        return sessionMapper.findByUserId(userId);
    }

    @Override
    public ChatSession createSession(Long userId, String title) {
        ChatSession session = new ChatSession();
        session.setUserId(userId);
        session.setTitle(title != null ? title : "新对话");
        session.setStatus("active");
        session.setMessageCount(0);
        save(session);
        return session;
    }

    @Override
    public List<ChatMessage> getSessionMessages(Long sessionId, Long userId) {
        ChatSession session = getById(sessionId);
        if (session == null || !session.getUserId().equals(userId)) {
            throw new AppException(AppStatusCode.SESSION_NOT_FOUND);
        }
        return messageMapper.findBySessionId(sessionId);
    }

    @Override
    public SseEmitter chatWithStream(Long sessionId, Long userId, String message) {
        ChatSession session = getById(sessionId);
        if (session == null || !session.getUserId().equals(userId)) {
            throw new AppException(AppStatusCode.SESSION_NOT_FOUND);
        }
        SseEmitter emitter = new SseEmitter(180000L); // 3min timeout

        executor(() -> {
            try {
                // 1. 保存用户消息
                ChatMessage userMsg = new ChatMessage();
                userMsg.setSessionId(sessionId);
                userMsg.setUserId(userId);
                userMsg.setRole("user");
                userMsg.setContent(message);
                userMsg.setMessageType("text");
                messageMapper.insert(userMsg);

                // 2. 检测危机关键词
                if (message.matches(".*(" + CRISIS_REGEX + ").*")) {
                    String keywords = Arrays.stream(CRISIS_REGEX.split("\\|"))
                            .filter(message::contains)
                            .collect(Collectors.joining(","));
                    crisisAlertService.createAlert(userId, sessionId, keywords, message, "high");
                    JSONObject crisis = new JSONObject();
                    crisis.set("type", "crisis");
                    crisis.set("message", "检测到用户高风险表达，用户ID: " + userId);
                    emitter.send(SseEmitter.event().name("crisis").data(crisis.toString()));
                }

                // 3. 构建 AI 消息列表
                List<Message> aiMessages = buildChatMessages(sessionId, message, userId);

                // 4. 流式调用 AI
                String response = doStreamChat(emitter, aiMessages);

                // 5. 保存 AI 回复
                String emotion = extractEmotion(response);
                ChatMessage aiMsg = new ChatMessage();
                aiMsg.setSessionId(sessionId);
                aiMsg.setUserId(userId);
                aiMsg.setRole("assistant");
                aiMsg.setContent(response);
                aiMsg.setMessageType("text");
                aiMsg.setEmotionTag(emotion);
                messageMapper.insert(aiMsg);

                // 6. 更新会话信息
                if (session != null) {
                    session.setMessageCount(session.getMessageCount() != null ?
                            session.getMessageCount() + 2 : 2);
                    if ("新对话".equals(session.getTitle()) && message.length() > 1) {
                        String title = message.length() > 30 ?
                                message.substring(0, 30) + "..." : message;
                        session.setTitle(title);
                    }
                    updateById(session);
                }

                // 7. 写入 Redis 上下文缓存
                String ctxKey = CONTEXT_PREFIX + sessionId;
                String prevCtx = (String) redisTemplate.opsForValue().get(ctxKey);
                String newCtx = (prevCtx != null ? prevCtx : "")
                        + "user: " + message + "\n"
                        + "assistant: " + response + "\n---\n";
                redisTemplate.opsForValue().set(ctxKey, newCtx, 1, TimeUnit.HOURS);

                // 8. 发送完成信号
                JSONObject done = new JSONObject();
                done.set("type", "done");
                done.set("emotion", emotion);
                emitter.send(SseEmitter.event().name("done").data(done.toString()));
                emitter.complete();

            } catch (IOException e) {
                // 客户端断开，正常结束
                try { emitter.complete(); } catch (Exception ignored) {}
            } catch (Exception e) {
                log.error("AI对话流异常 sessionId={}", sessionId, e);
                try {
                    JSONObject err = new JSONObject();
                    err.set("type", "error");
                    err.set("message", "AI回复生成失败，请重试");
                    emitter.send(SseEmitter.event().name("error").data(err.toString()));
                } catch (IOException ignored) {}
                try { emitter.completeWithError(e); } catch (Exception ignored) {}
            }
        });

        return emitter;
    }

    /**
     * 构建 AI 对话消息列表（系统提示 + 历史上下文 + 当前消息）
     */
    private List<Message> buildChatMessages(Long sessionId, String currentMsg, Long userId) {
        List<Message> messages = new ArrayList<>();

        // 系统提示
        Message systemMsg = new SystemPromptTemplate(SYSTEM_PROMPT).createMessage();
        messages.add(systemMsg);

        // 读取最近的上下文历史（最多5轮对话，避免超长上下文）
        String ctxKey = CONTEXT_PREFIX + sessionId;
        String ctx = (String) redisTemplate.opsForValue().get(ctxKey);
        if (ctx != null && !ctx.isEmpty()) {
            String[] rounds = ctx.split("\n---\n");
            int start = Math.max(0, rounds.length - 10); // 最多取最近10条消息（5轮）
            for (int i = start; i < rounds.length; i++) {
                String round = rounds[i].trim();
                if (round.isEmpty()) continue;
                String[] parts = round.split("\n", 2);
                if (parts.length == 2) {
                    String role = parts[0];
                    String content = parts[1];
                    if (role.startsWith("user:")) {
                        messages.add(new UserMessage(content));
                    } else if (role.startsWith("assistant:")) {
                        messages.add(new AssistantMessage(content));
                    }
                }
            }
        }

        // 当前用户消息
        messages.add(new UserMessage(currentMsg));
        return messages;
    }

    /**
     * 流式调用 AI 并发送 SSE，返回完整回复文本
     */
    private String doStreamChat(SseEmitter emitter, List<Message> messages) throws Exception {
        StringBuilder fullResponse = new StringBuilder();
        Object lock = new Object();
        boolean[] completed = {false};
        Throwable[] errorRef = {null};

        Prompt prompt = new Prompt(messages);
        chatModel.stream(prompt).subscribe(
                chunk -> {
                    String text = chunk.getResult() != null ?
                            chunk.getResult().getOutput().getText() : "";
                    if (text != null && !text.isEmpty()) {
                        fullResponse.append(text);
                        try {
                            emitter.send(SseEmitter.event().name("message").data(text));
                        } catch (IOException e) {
                            throw new RuntimeException(e);
                        }
                    }
                },
                error -> {
                    errorRef[0] = error;
                    synchronized (lock) { completed[0] = true; lock.notify(); }
                },
                () -> {
                    synchronized (lock) { completed[0] = true; lock.notify(); }
                }
        );

        // 等待 AI 流完成
        synchronized (lock) {
            while (!completed[0]) {
                lock.wait(1000);
            }
        }

        if (errorRef[0] != null) {
            throw new RuntimeException("AI调用失败", errorRef[0]);
        }

        return fullResponse.toString();
    }

    private void executor(Runnable task) {
        new Thread(task).start();
    }

    @Override
    public Map<String, Object> getEmotionAnalysis(Long userId) {
        List<String> emotionTags = messageMapper.findEmotionTagsByUserId(userId);
        Integer totalMessages = messageMapper.countByUserId(userId);

        Map<String, Object> result = new HashMap<>();
        result.put("totalMessages", totalMessages);
        result.put("emotionTags", emotionTags);

        Map<String, Long> emotionCount = emotionTags.stream()
                .filter(e -> e != null && !e.isEmpty())
                .collect(Collectors.groupingBy(e -> e, Collectors.counting()));
        result.put("emotionDistribution", emotionCount);

        return result;
    }

    private String extractEmotion(String response) {
        if (response == null || response.isEmpty()) return "平静";
        int idx = response.lastIndexOf("[情绪:");
        if (idx != -1) {
            int end = response.indexOf("]", idx);
            if (end != -1) {
                return response.substring(idx + 4, end).trim();
            }
        }
        return "平静";
    }
}
