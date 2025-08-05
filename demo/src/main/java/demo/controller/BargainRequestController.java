package demo.controller;

import demo.model.BargainRequest;
import demo.service.BargainRequestService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/bargain-request")
@CrossOrigin(origins = {"http://localhost:8080", "http://127.0.0.1:8080", "http://localhost:8081", "http://127.0.0.1:8081", "http://localhost:3000", "http://127.0.0.1:3000", "http://localhost:8000", "http://127.0.0.1:8000"})
public class BargainRequestController {
    
    @Autowired
    private BargainRequestService bargainRequestService;
    
    /**
     * 提交砍价请求
     */
    @PostMapping("/submit")
    public ResponseEntity<Map<String, Object>> submitBargainRequest(@RequestBody Map<String, Object> request) {
        try {
            Long bargainActivityId = Long.valueOf(request.get("bargainActivityId").toString());
            Long userId = Long.valueOf(request.get("userId").toString());
            String userName = (String) request.get("userName");
            String userPhone = (String) request.get("userPhone");
            BigDecimal bargainAmount = new BigDecimal(request.get("bargainAmount").toString());
            
            BargainRequest bargainRequest = bargainRequestService.submitBargainRequest(
                bargainActivityId, userId, userName, userPhone, bargainAmount);
            
            Map<String, Object> response = new HashMap<>();
            response.put("success", true);
            response.put("message", "砍价请求提交成功");
            response.put("data", bargainRequest);
            
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            Map<String, Object> response = new HashMap<>();
            response.put("success", false);
            response.put("message", "砍价请求提交失败: " + e.getMessage());
            return ResponseEntity.badRequest().body(response);
        }
    }
    
    /**
     * 商家处理砍价请求
     */
    @PostMapping("/process")
    public ResponseEntity<Map<String, Object>> processBargainRequest(@RequestBody Map<String, Object> request) {
        try {
            Long requestId = Long.valueOf(request.get("requestId").toString());
            String statusStr = (String) request.get("status");
            String replyNote = (String) request.get("replyNote");
            
            BargainRequest.BargainStatus status = BargainRequest.BargainStatus.valueOf(statusStr.toUpperCase());
            
            BargainRequest bargainRequest = bargainRequestService.processBargainRequest(requestId, status, replyNote);
            
            Map<String, Object> response = new HashMap<>();
            response.put("success", true);
            response.put("message", "砍价请求处理成功");
            response.put("data", bargainRequest);
            
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            Map<String, Object> response = new HashMap<>();
            response.put("success", false);
            response.put("message", "砍价请求处理失败: " + e.getMessage());
            return ResponseEntity.badRequest().body(response);
        }
    }
    
    /**
     * 获取商家的砍价请求列表
     */
    @GetMapping("/merchant/{merchantId}")
    public ResponseEntity<Map<String, Object>> getMerchantBargainRequests(@PathVariable Long merchantId) {
        try {
            System.out.println("=== Controller收到请求，商家ID: " + merchantId + " ===");
            
            List<BargainRequest> requests = bargainRequestService.getMerchantBargainRequests(merchantId);
            
            System.out.println("=== Controller返回数据，数量: " + requests.size() + " ===");
            
            Map<String, Object> response = new HashMap<>();
            response.put("success", true);
            response.put("data", requests);
            
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            System.out.println("=== Controller发生异常: " + e.getMessage() + " ===");
            e.printStackTrace();
            
            Map<String, Object> response = new HashMap<>();
            response.put("success", false);
            response.put("message", "获取砍价请求失败: " + e.getMessage());
            return ResponseEntity.badRequest().body(response);
        }
    }
    
    /**
     * 获取用户的砍价请求列表
     */
    @GetMapping("/user/{userId}")
    public ResponseEntity<Map<String, Object>> getUserBargainRequests(@PathVariable Long userId) {
        try {
            List<BargainRequest> requests = bargainRequestService.getUserBargainRequests(userId);
            
            Map<String, Object> response = new HashMap<>();
            response.put("success", true);
            response.put("data", requests);
            
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            Map<String, Object> response = new HashMap<>();
            response.put("success", false);
            response.put("message", "获取砍价请求失败: " + e.getMessage());
            return ResponseEntity.badRequest().body(response);
        }
    }
    
    /**
     * 根据状态获取商家的砍价请求
     */
    @GetMapping("/merchant/{merchantId}/status/{status}")
    public ResponseEntity<Map<String, Object>> getMerchantBargainRequestsByStatus(
            @PathVariable Long merchantId, @PathVariable String status) {
        try {
            BargainRequest.BargainStatus bargainStatus = BargainRequest.BargainStatus.valueOf(status.toUpperCase());
            List<BargainRequest> requests = bargainRequestService.getMerchantBargainRequestsByStatus(merchantId, bargainStatus);
            
            Map<String, Object> response = new HashMap<>();
            response.put("success", true);
            response.put("data", requests);
            
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            Map<String, Object> response = new HashMap<>();
            response.put("success", false);
            response.put("message", "获取砍价请求失败: " + e.getMessage());
            return ResponseEntity.badRequest().body(response);
        }
    }
    
    /**
     * 删除商家的所有砍价请求
     */
    @DeleteMapping("/merchant/{merchantId}")
    public ResponseEntity<Map<String, Object>> deleteAllMerchantBargainRequests(@PathVariable Long merchantId) {
        try {
            int deletedCount = bargainRequestService.deleteAllMerchantBargainRequests(merchantId);
            
            Map<String, Object> response = new HashMap<>();
            response.put("success", true);
            response.put("message", "成功删除 " + deletedCount + " 个砍价请求");
            response.put("deletedCount", deletedCount);
            
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            Map<String, Object> response = new HashMap<>();
            response.put("success", false);
            response.put("message", "删除砍价请求失败: " + e.getMessage());
            return ResponseEntity.badRequest().body(response);
        }
    }
} 