package demo.controller;

import demo.service.ShopService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.Map;

@RestController
@RequestMapping("/api/user-quota")
@CrossOrigin(origins = {"http://localhost:8080", "http://127.0.0.1:8080", "http://localhost:8081", "http://127.0.0.1:8081", "http://localhost:3000", "http://127.0.0.1:3000", "http://localhost:8000", "http://127.0.0.1:8000"})
public class UserQuotaController {
    
    @Autowired
    private ShopService shopService;
    
    /**
     * 刷新所有店铺的名额到原始数量
     * 实际重置数据库中的名额到原始数量
     */
    @PostMapping("/refresh/{userId}")
    public ResponseEntity<Map<String, Object>> refreshQuotas(@PathVariable Long userId) {
        try {
            int refreshedCount = shopService.refreshQuotasForUser(userId);

            Map<String, Object> response = new HashMap<>();
            response.put("success", true);
            response.put("message", "成功重置 " + refreshedCount + " 个活动的名额");
            response.put("refreshedCount", refreshedCount);
            Map<String, Integer> originalQuotas = new HashMap<>();
            originalQuotas.put("外婆家", 3);
            originalQuotas.put("肯德基", 5);
            originalQuotas.put("麦当劳", 1);
            originalQuotas.put("takeout", 20);
            originalQuotas.put("groupbuy", 15);
            response.put("originalQuotas", originalQuotas);

            return ResponseEntity.ok(response);
        } catch (Exception e) {
            Map<String, Object> response = new HashMap<>();
            response.put("success", false);
            response.put("message", "重置名额失败: " + e.getMessage());
            return ResponseEntity.badRequest().body(response);
        }
    }
} 