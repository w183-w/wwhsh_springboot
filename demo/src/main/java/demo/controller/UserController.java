package demo.controller;

import demo.model.User;
import demo.service.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import org.springframework.security.core.Authentication;
import org.springframework.http.ResponseEntity;
import org.springframework.http.HttpStatus;
import java.util.HashMap;
import java.util.Map;
import demo.util.JwtUtil;

@RestController
@RequestMapping("/api/user")
public class UserController {
    @Autowired
    private UserService userService;

    @PostMapping("/register")
    public User register(@RequestBody User user) {
        return userService.register(user);

        
    }

    @PostMapping("/login")
    public ResponseEntity<?> login(@RequestBody User user) {
        System.out.println("前端传来的 user: " + user);
        User dbUser = userService.login(user.getUsername(), user.getPassword());
        if (dbUser != null) {
            // 检查用户状态
            if (dbUser.getStatus() == null) {
                // 如果status为null，设置为normal
                dbUser.setStatus("normal");
                userService.updateUser(dbUser);
            } else if ("banned".equals(dbUser.getStatus())) {
                Map<String, Object> result = new HashMap<>();
                result.put("success", false);
                result.put("message", "账号已被封禁，请联系管理员");
                return ResponseEntity.status(HttpStatus.FORBIDDEN).body(result);
            }
            
            String token = JwtUtil.generateToken(dbUser.getUsername());
            Map<String, Object> result = new HashMap<>();
            result.put("success", true);
            result.put("message", "登录成功");
            result.put("token", token);
            result.put("user", dbUser);
            return ResponseEntity.ok(result);
        } else {
            Map<String, Object> result = new HashMap<>();
            result.put("success", false);
            result.put("message", "用户名或密码错误");
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(result);
        }
    }

    @GetMapping("/profile/{userId}")
    public ResponseEntity<?> getUserProfile(@PathVariable Long userId) {
        User user = userService.getUserById(userId);
        if (user != null) {
            Map<String, Object> result = new HashMap<>();
            result.put("success", true);
            result.put("data", user);
            return ResponseEntity.ok(result);
        } else {
            Map<String, Object> result = new HashMap<>();
            result.put("success", false);
            result.put("message", "用户不存在");
            return ResponseEntity.notFound().build();
        }
    }

    @GetMapping("/stats/{userId}")
    public ResponseEntity<?> getUserStats(@PathVariable Long userId) {
        Map<String, Object> stats = userService.getUserStats(userId);
        Map<String, Object> result = new HashMap<>();
        result.put("success", true);
        result.put("data", stats);
        return ResponseEntity.ok(result);
    }

    @PutMapping("/update")
    public ResponseEntity<?> updateUser(@RequestBody User user) {
        User updatedUser = userService.updateUser(user);
        if (updatedUser != null) {
            Map<String, Object> result = new HashMap<>();
            result.put("success", true);
            result.put("message", "用户信息更新成功");
            result.put("data", updatedUser);
            return ResponseEntity.ok(result);
        } else {
            Map<String, Object> result = new HashMap<>();
            result.put("success", false);
            result.put("message", "用户信息更新失败");
            return ResponseEntity.badRequest().body(result);
        }
    }

    @PostMapping("/withdraw/{userId}")
    public ResponseEntity<?> withdraw(@PathVariable Long userId, @RequestBody Map<String, Object> request) {
        try {
            Double amount = Double.parseDouble(request.get("amount").toString());
            String withdrawMethod = (String) request.get("withdrawMethod");
            String accountInfo = (String) request.get("accountInfo");
            String realName = (String) request.get("realName");
            
            Map<String, Object> result = userService.processWithdraw(userId, amount, withdrawMethod, accountInfo, realName);
            return ResponseEntity.ok(result);
        } catch (Exception e) {
            Map<String, Object> result = new HashMap<>();
            result.put("success", false);
            result.put("message", "提现失败：" + e.getMessage());
            return ResponseEntity.badRequest().body(result);
        }
    }
} 