package demo.controller;

import demo.model.Feedback;
import demo.service.FeedbackService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/feedback")
@CrossOrigin(origins = {"http://localhost:8080", "http://127.0.0.1:8080", "http://localhost:8081", "http://127.0.0.1:8081", "http://localhost:3000", "http://127.0.0.1:3000", "http://localhost:8000", "http://127.0.0.1:8000"})
public class FeedbackController {
    
    @Autowired
    private FeedbackService feedbackService;
    
    // 创建反馈
    @PostMapping("/create")
    public ResponseEntity<Map<String, Object>> createFeedback(@RequestBody Feedback feedback) {
        Map<String, Object> response = new HashMap<>();
        try {
            Feedback savedFeedback = feedbackService.createFeedback(feedback);
            response.put("success", true);
            response.put("message", "反馈提交成功");
            response.put("data", savedFeedback);
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            response.put("success", false);
            response.put("message", "反馈提交失败: " + e.getMessage());
            return ResponseEntity.badRequest().body(response);
        }
    }
    
    // 获取所有反馈
    @GetMapping("/all")
    public ResponseEntity<Map<String, Object>> getAllFeedbacks() {
        Map<String, Object> response = new HashMap<>();
        try {
            List<Feedback> feedbacks = feedbackService.findAll();
            response.put("success", true);
            response.put("message", "获取反馈成功");
            response.put("data", feedbacks);
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            response.put("success", false);
            response.put("message", "获取反馈失败: " + e.getMessage());
            return ResponseEntity.badRequest().body(response);
        }
    }
    
    // 根据状态获取反馈
    @GetMapping("/status/{status}")
    public ResponseEntity<Map<String, Object>> getFeedbacksByStatus(@PathVariable String status) {
        Map<String, Object> response = new HashMap<>();
        try {
            List<Feedback> feedbacks = feedbackService.findByStatus(status);
            response.put("success", true);
            response.put("message", "获取反馈成功");
            response.put("data", feedbacks);
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            response.put("success", false);
            response.put("message", "获取反馈失败: " + e.getMessage());
            return ResponseEntity.badRequest().body(response);
        }
    }
    
    // 根据用户ID获取反馈
    @GetMapping("/user/{userId}")
    public ResponseEntity<Map<String, Object>> getFeedbacksByUserId(@PathVariable Long userId) {
        Map<String, Object> response = new HashMap<>();
        try {
            List<Feedback> feedbacks = feedbackService.findByUserId(userId);
            response.put("success", true);
            response.put("message", "获取反馈成功");
            response.put("data", feedbacks);
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            response.put("success", false);
            response.put("message", "获取反馈失败: " + e.getMessage());
            return ResponseEntity.badRequest().body(response);
        }
    }
    
    // 根据订单号获取反馈
    @GetMapping("/order/{orderNo}")
    public ResponseEntity<Map<String, Object>> getFeedbacksByOrderNo(@PathVariable String orderNo) {
        Map<String, Object> response = new HashMap<>();
        try {
            List<Feedback> feedbacks = feedbackService.findByOrderNo(orderNo);
            response.put("success", true);
            response.put("message", "获取反馈成功");
            response.put("data", feedbacks);
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            response.put("success", false);
            response.put("message", "获取反馈失败: " + e.getMessage());
            return ResponseEntity.badRequest().body(response);
        }
    }
    
    // 审核通过反馈
    @PostMapping("/{id}/approve")
    public ResponseEntity<Map<String, Object>> approveFeedback(@PathVariable Long id) {
        Map<String, Object> response = new HashMap<>();
        try {
            Feedback feedback = feedbackService.approveFeedback(id);
            if (feedback != null) {
                response.put("success", true);
                response.put("message", "反馈审核通过成功");
                response.put("data", feedback);
                return ResponseEntity.ok(response);
            } else {
                response.put("success", false);
                response.put("message", "反馈不存在");
                return ResponseEntity.notFound().build();
            }
        } catch (Exception e) {
            response.put("success", false);
            response.put("message", "审核失败: " + e.getMessage());
            return ResponseEntity.badRequest().body(response);
        }
    }
    
    // 驳回反馈
    @PostMapping("/{id}/reject")
    public ResponseEntity<Map<String, Object>> rejectFeedback(@PathVariable Long id, @RequestBody Map<String, String> request) {
        Map<String, Object> response = new HashMap<>();
        try {
            String reason = request.get("reason");
            Feedback feedback = feedbackService.rejectFeedback(id, reason);
            if (feedback != null) {
                response.put("success", true);
                response.put("message", "反馈驳回成功");
                response.put("data", feedback);
                return ResponseEntity.ok(response);
            } else {
                response.put("success", false);
                response.put("message", "反馈不存在");
                return ResponseEntity.notFound().build();
            }
        } catch (Exception e) {
            response.put("success", false);
            response.put("message", "驳回失败: " + e.getMessage());
            return ResponseEntity.badRequest().body(response);
        }
    }
    
    // 删除反馈
    @DeleteMapping("/{id}")
    public ResponseEntity<Map<String, Object>> deleteFeedback(@PathVariable Long id) {
        Map<String, Object> response = new HashMap<>();
        try {
            feedbackService.deleteFeedback(id);
            response.put("success", true);
            response.put("message", "反馈删除成功");
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            response.put("success", false);
            response.put("message", "删除失败: " + e.getMessage());
            return ResponseEntity.badRequest().body(response);
        }
    }
    
    // 更新反馈
    @PutMapping("/{id}")
    public ResponseEntity<Map<String, Object>> updateFeedback(@PathVariable Long id, @RequestBody Feedback feedback) {
        Map<String, Object> response = new HashMap<>();
        try {
            feedback.setId(id);
            feedback.setUpdateTime(LocalDateTime.now());
            Feedback updatedFeedback = feedbackService.updateFeedback(feedback);
            if (updatedFeedback != null) {
                response.put("success", true);
                response.put("message", "反馈更新成功");
                response.put("data", updatedFeedback);
                return ResponseEntity.ok(response);
            } else {
                response.put("success", false);
                response.put("message", "反馈不存在");
                return ResponseEntity.notFound().build();
            }
        } catch (Exception e) {
            response.put("success", false);
            response.put("message", "更新失败: " + e.getMessage());
            return ResponseEntity.badRequest().body(response);
        }
    }
} 