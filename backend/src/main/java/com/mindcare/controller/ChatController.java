package com.mindcare.controller;

import com.mindcare.common.Result;
import com.mindcare.entity.ChatSession;
import com.mindcare.entity.ChatMessage;
import com.mindcare.security.JwtUtils;
import com.mindcare.security.SecurityUtils;
import com.mindcare.service.ChatService;
import jakarta.servlet.http.HttpServletRequest;
import lombok.RequiredArgsConstructor;
import org.springframework.util.StringUtils;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.method.annotation.SseEmitter;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/chat")
@RequiredArgsConstructor
public class ChatController {

    private final ChatService chatService;
    private final SecurityUtils securityUtils;
    private final JwtUtils jwtUtils;

    @GetMapping("/sessions")
    public Result<List<ChatSession>> getSessions() {
        Long userId = securityUtils.getCurrentUserId();
        return Result.success(chatService.getUserSessions(userId));
    }

    @PostMapping("/sessions")
    public Result<ChatSession> createSession(@RequestBody Map<String, String> params) {
        Long userId = securityUtils.getCurrentUserId();
        return Result.success(chatService.createSession(userId, params.get("title")));
    }

    @GetMapping("/sessions/{sessionId}/messages")
    public Result<List<ChatMessage>> getMessages(@PathVariable Long sessionId) {
        Long userId = securityUtils.getCurrentUserId();
        return Result.success(chatService.getSessionMessages(sessionId, userId));
    }

    @GetMapping("/sessions/{sessionId}/stream")
    public SseEmitter chatStream(@PathVariable Long sessionId, @RequestParam String message, HttpServletRequest request) {
        Long userId = resolveUserId(request);
        if (userId == null) {
            SseEmitter emitter = new SseEmitter(0L);
            try {
                emitter.send(SseEmitter.event().name("error").data("未登录或token已过期"));
            } catch (Exception ignored) {}
            emitter.complete();
            return emitter;
        }
        return chatService.chatWithStream(sessionId, userId, message);
    }

    @GetMapping("/emotion/analysis")
    public Result<Map<String, Object>> getEmotionAnalysis() {
        Long userId = securityUtils.getCurrentUserId();
        return Result.success(chatService.getEmotionAnalysis(userId));
    }

    private Long resolveUserId(HttpServletRequest request) {
        String bearerToken = request.getHeader("Authorization");
        if (StringUtils.hasText(bearerToken) && bearerToken.startsWith("Bearer ")) {
            String token = bearerToken.substring(7);
            if (jwtUtils.validateToken(token)) {
                return jwtUtils.getUserIdFromToken(token);
            }
        }
        return null;
    }
}
