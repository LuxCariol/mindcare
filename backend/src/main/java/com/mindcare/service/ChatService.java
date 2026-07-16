package com.mindcare.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.mindcare.entity.ChatSession;
import com.mindcare.entity.ChatMessage;
import org.springframework.web.servlet.mvc.method.annotation.SseEmitter;

import java.util.List;
import java.util.Map;

public interface ChatService extends IService<ChatSession> {
    List<ChatSession> getUserSessions(Long userId);
    ChatSession createSession(Long userId, String title);
    List<ChatMessage> getSessionMessages(Long sessionId, Long userId);
    SseEmitter chatWithStream(Long sessionId, Long userId, String message);
    Map<String, Object> getEmotionAnalysis(Long userId);
}
