package demo.controller;

import demo.model.Merchant;
import demo.service.MerchantService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.Map;

@RestController
@RequestMapping("/api/merchant")
public class MerchantController {
    @Autowired
    private MerchantService merchantService;
    
    @PostMapping("/register")
    public ResponseEntity<?> register(@RequestBody Merchant merchant) {
        Merchant registeredMerchant = merchantService.register(merchant);
        if (registeredMerchant != null) {
            Map<String, Object> result = new HashMap<>();
            result.put("success", true);
            result.put("message", "商家注册成功");
            result.put("data", registeredMerchant);
            return ResponseEntity.ok(result);
        } else {
            Map<String, Object> result = new HashMap<>();
            result.put("success", false);
            result.put("message", "用户名已存在");
            return ResponseEntity.badRequest().body(result);
        }
    }
    
    @PostMapping("/login")
    public ResponseEntity<?> login(@RequestBody Map<String, String> loginRequest) {
        String username = loginRequest.get("username");
        String password = loginRequest.get("password");
        
        System.out.println("前端传来的登录请求 - 用户名: " + username + ", 密码: " + password);
        
        Merchant dbMerchant = merchantService.login(username, password);
        if (dbMerchant != null) {
            // 检查商家状态
            if (dbMerchant.getStatus() == null) {
                // 如果status为null，设置为normal
                dbMerchant.setStatus("normal");
                merchantService.updateMerchant(dbMerchant);
            } else if ("banned".equals(dbMerchant.getStatus())) {
                Map<String, Object> result = new HashMap<>();
                result.put("success", false);
                result.put("message", "账号已被封禁，请联系管理员");
                return ResponseEntity.status(HttpStatus.FORBIDDEN).body(result);
            }
            
            String token = demo.util.JwtUtil.generateToken(dbMerchant.getUsername());
            Map<String, Object> result = new HashMap<>();
            result.put("success", true);
            result.put("message", "登录成功");
            result.put("token", token);
            result.put("username", dbMerchant.getUsername());
            result.put("data", dbMerchant);
            return ResponseEntity.ok(result);
        } else {
            Map<String, Object> result = new HashMap<>();
            result.put("success", false);
            result.put("message", "用户名或密码错误");
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(result);
        }
    }
} 