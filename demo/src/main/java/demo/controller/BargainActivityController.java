package demo.controller;

import demo.model.BargainActivity;
import demo.service.BargainActivityService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/bargain")
@CrossOrigin(origins = {"http://localhost:8080", "http://127.0.0.1:8080"})
public class BargainActivityController {
    
    @Autowired
    private BargainActivityService bargainActivityService;
    
    // 添加砍价活动
    @PostMapping("/add")
    public ResponseEntity<Map<String, Object>> addBargainActivity(@RequestBody BargainActivity bargainActivity) {
        Map<String, Object> response = new HashMap<>();
        try {
            BargainActivity saved = bargainActivityService.addBargainActivity(bargainActivity);
            response.put("success", true);
            response.put("message", "砍价活动添加成功");
            response.put("data", saved);
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            response.put("success", false);
            response.put("message", "砍价活动添加失败: " + e.getMessage());
            return ResponseEntity.badRequest().body(response);
        }
    }
    
    // 根据商家ID获取砍价活动列表
    @GetMapping("/merchant/{merchantId}")
    public ResponseEntity<Map<String, Object>> getBargainActivitiesByMerchant(@PathVariable Long merchantId) {
        Map<String, Object> response = new HashMap<>();
        try {
            List<BargainActivity> activities = bargainActivityService.findByMerchantId(merchantId);
            response.put("success", true);
            response.put("message", "获取砍价活动列表成功");
            response.put("data", activities);
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            response.put("success", false);
            response.put("message", "获取砍价活动列表失败: " + e.getMessage());
            return ResponseEntity.badRequest().body(response);
        }
    }
    
    // 获取所有活跃的砍价活动（用户端使用）
    @GetMapping("/all")
    public ResponseEntity<Map<String, Object>> getAllActiveBargainActivities() {
        Map<String, Object> response = new HashMap<>();
        try {
            List<BargainActivity> activities = bargainActivityService.findAllActive();
            response.put("success", true);
            response.put("message", "获取砍价活动列表成功");
            response.put("data", activities);
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            response.put("success", false);
            response.put("message", "获取砍价活动列表失败: " + e.getMessage());
            return ResponseEntity.badRequest().body(response);
        }
    }
    
    // 根据分类获取砍价活动
    @GetMapping("/category/{category}")
    public ResponseEntity<Map<String, Object>> getBargainActivitiesByCategory(@PathVariable String category) {
        Map<String, Object> response = new HashMap<>();
        try {
            List<BargainActivity> activities = bargainActivityService.findByCategory(category);
            response.put("success", true);
            response.put("message", "获取砍价活动列表成功");
            response.put("data", activities);
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            response.put("success", false);
            response.put("message", "获取砍价活动列表失败: " + e.getMessage());
            return ResponseEntity.badRequest().body(response);
        }
    }
    
    // 搜索砍价活动
    @GetMapping("/search")
    public ResponseEntity<Map<String, Object>> searchBargainActivities(@RequestParam String keyword) {
        Map<String, Object> response = new HashMap<>();
        try {
            List<BargainActivity> activities = bargainActivityService.searchByKeyword(keyword);
            response.put("success", true);
            response.put("message", "搜索砍价活动成功");
            response.put("data", activities);
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            response.put("success", false);
            response.put("message", "搜索砍价活动失败: " + e.getMessage());
            return ResponseEntity.badRequest().body(response);
        }
    }
    
    // 更新砍价活动
    @PutMapping("/{id}")
    public ResponseEntity<Map<String, Object>> updateBargainActivity(@PathVariable Long id, @RequestBody BargainActivity bargainActivity) {
        Map<String, Object> response = new HashMap<>();
        try {
            // 添加调试日志
            System.out.println("更新砍价活动 - ID: " + id);
            System.out.println("接收到的数据: " + bargainActivity.toString());
            System.out.println("图片URL: " + bargainActivity.getImageUrl());
            
            bargainActivity.setId(id);
            BargainActivity updated = bargainActivityService.updateBargainActivity(bargainActivity);
            
            // 添加更新后的调试日志
            System.out.println("更新后的数据: " + updated.toString());
            System.out.println("更新后的图片URL: " + updated.getImageUrl());
            
            response.put("success", true);
            response.put("message", "砍价活动更新成功");
            response.put("data", updated);
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            System.err.println("更新砍价活动失败: " + e.getMessage());
            e.printStackTrace();
            response.put("success", false);
            response.put("message", "砍价活动更新失败: " + e.getMessage());
            return ResponseEntity.badRequest().body(response);
        }
    }
    
    // 删除砍价活动
    @DeleteMapping("/{id}")
    public ResponseEntity<Map<String, Object>> deleteBargainActivity(@PathVariable Long id) {
        Map<String, Object> response = new HashMap<>();
        try {
            bargainActivityService.deleteBargainActivity(id);
            response.put("success", true);
            response.put("message", "砍价活动删除成功");
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            response.put("success", false);
            response.put("message", "砍价活动删除失败: " + e.getMessage());
            return ResponseEntity.badRequest().body(response);
        }
    }
    
    // 根据商家ID统计砍价活动数量
    @GetMapping("/count/{merchantId}")
    public ResponseEntity<Map<String, Object>> countBargainActivitiesByMerchant(@PathVariable Long merchantId) {
        Map<String, Object> response = new HashMap<>();
        try {
            long count = bargainActivityService.countByMerchantId(merchantId);
            response.put("success", true);
            response.put("message", "获取砍价活动数量成功");
            response.put("data", count);
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            response.put("success", false);
            response.put("message", "获取砍价活动数量失败: " + e.getMessage());
            return ResponseEntity.badRequest().body(response);
        }
    }
} 