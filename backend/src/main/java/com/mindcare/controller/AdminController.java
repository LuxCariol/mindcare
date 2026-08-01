package com.mindcare.controller;

import com.mindcare.common.Result;
import com.mindcare.entity.*;
import com.mindcare.security.SecurityUtils;
import com.mindcare.service.*;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/admin")
@RequiredArgsConstructor
public class AdminController {

    private final CrisisAlertService crisisAlertService;
    private final NotificationService notificationService;
    private final com.mindcare.service.StatsService statsService;
    private final SecurityUtils securityUtils;
    private final UserService userService;
    private final CounselorService counselorService;
    private final ArticleService articleService;

    // ====== 仪表盘统计 ======
    @GetMapping("/stats")
    public Result<Map<String, Object>> getStats() {
        return Result.success(statsService.getDashboardStats());
    }

    // ====== 危机预警管理 ======
    @GetMapping("/crisis-alerts")
    public Result<List<CrisisAlert>> getCrisisAlerts(@RequestParam(required = false) String status) {
        return Result.success(crisisAlertService.getAlerts(status));
    }

    @PutMapping("/crisis-alerts/{id}/handle")
    public Result<CrisisAlert> handleCrisis(@PathVariable Long id, @RequestBody Map<String, String> params) {
        Long handlerId = securityUtils.getCurrentUserId();
        return Result.success(crisisAlertService.handleAlert(id, handlerId, params.get("note"), params.get("status")));
    }

    @GetMapping("/crisis-alerts/pending-count")
    public Result<Long> getPendingCount() {
        return Result.success(crisisAlertService.getPendingCount());
    }

    // ====== 用户管理 ======
    @GetMapping("/users")
    public Result<List<User>> getUsers() {
        List<User> users = userService.list();
        users.forEach(u -> u.setPassword(null));
        return Result.success(users);
    }

    @PutMapping("/users/{id}/status")
    public Result<?> toggleUserStatus(@PathVariable Long id, @RequestBody Map<String, Integer> params) {
        User user = userService.getById(id);
        if (user != null) { user.setStatus(params.get("status")); userService.updateById(user); }
        return Result.success();
    }

    // ====== 咨询师审核 ======
    @GetMapping("/counselors")
    public Result<List<Counselor>> getCounselors(@RequestParam(required = false) String status) {
        if (status != null && !status.isEmpty()) {
            return Result.success(counselorService.lambdaQuery().eq(Counselor::getStatus, status).list());
        }
        return Result.success(counselorService.list());
    }

    @PutMapping("/counselors/{id}/review")
    public Result<?> reviewCounselor(@PathVariable Long id, @RequestBody Map<String, String> params) {
        Counselor c = counselorService.getById(id);
        if (c != null) { c.setStatus(params.get("status")); counselorService.updateById(c); }
        return Result.success();
    }

    // ====== 文章管理 ======
    @GetMapping("/articles")
    public Result<List<Article>> getArticles(@RequestParam(required = false) String status) {
        if (status != null && !status.isEmpty()) {
            return Result.success(articleService.lambdaQuery().eq(Article::getStatus, status).list());
        }
        return Result.success(articleService.list());
    }

    @PostMapping("/articles")
    public Result<Article> createArticle(@RequestBody Article article) {
        article.setAuthorId(securityUtils.getCurrentUserId());
        article.setViewCount(0);
        articleService.save(article);
        return Result.success(article);
    }

    @PutMapping("/articles/{id}")
    public Result<?> updateArticle(@PathVariable Long id, @RequestBody Article article) {
        article.setId(id);
        articleService.updateById(article);
        return Result.success();
    }

    @DeleteMapping("/articles/{id}")
    public Result<?> deleteArticle(@PathVariable Long id) {
        articleService.removeById(id);
        return Result.success();
    }

    // ====== 通知管理（发送系统通知给所有用户） ======
    @PostMapping("/notifications/broadcast")
    public Result<?> broadcastNotification(@RequestBody Map<String, String> params) {
        List<User> users = userService.list();
        for (User u : users) {
            notificationService.sendNotification(u.getId(), "system", params.get("title"), params.get("content"), null);
        }
        return Result.success();
    }
}
