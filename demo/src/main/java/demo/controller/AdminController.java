package demo.controller;

import demo.model.User;
import demo.model.Merchant;
import demo.model.Shop;
import demo.model.UserOrder;
import demo.model.Feedback;
import demo.model.BargainRequest;
import demo.repository.UserRepository;
import demo.repository.MerchantRepository;
import demo.repository.ShopRepository;
import demo.repository.UserOrderRepository;
import demo.repository.FeedbackRepository;
import demo.repository.BargainRequestRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import org.springframework.http.ResponseEntity;
import org.springframework.http.HttpStatus;
import java.util.HashMap;
import java.util.Map;
import java.util.List;
import java.util.ArrayList;

@RestController
@RequestMapping("/api/admin")
@CrossOrigin
public class AdminController {
    
    @Autowired
    private UserRepository userRepository;
    
    @Autowired
    private MerchantRepository merchantRepository;
    
    @Autowired
    private ShopRepository shopRepository;
    
    @Autowired
    private UserOrderRepository userOrderRepository;
    
    @Autowired
    private FeedbackRepository feedbackRepository;
    
    @Autowired
    private BargainRequestRepository bargainRequestRepository;
    
    // 管理员登录
    @PostMapping("/login")
    public ResponseEntity<?> adminLogin(@RequestBody Map<String, String> loginRequest) {
        String username = loginRequest.get("username");
        String password = loginRequest.get("password");
        
        System.out.println("管理员登录请求 - 用户名: " + username + ", 密码: " + password);
        
        // 检查是否是管理员账号（这里假设admin用户就是管理员）
        User adminUser = userRepository.findByUsername(username);
        if (adminUser != null && adminUser.getPassword().equals(password)) {
            // 检查用户状态
            if (adminUser.getStatus() == null) {
                // 如果status为null，设置为normal
                adminUser.setStatus("normal");
                userRepository.save(adminUser);
            } else if ("banned".equals(adminUser.getStatus())) {
                Map<String, Object> result = new HashMap<>();
                result.put("success", false);
                result.put("message", "账号已被封禁，请联系管理员");
                return ResponseEntity.status(HttpStatus.FORBIDDEN).body(result);
            }
            
            String token = demo.util.JwtUtil.generateToken(adminUser.getUsername());
            Map<String, Object> result = new HashMap<>();
            result.put("success", true);
            result.put("message", "管理员登录成功");
            result.put("token", token);
            result.put("username", adminUser.getUsername());
            result.put("data", adminUser);
            return ResponseEntity.ok(result);
        } else {
            Map<String, Object> result = new HashMap<>();
            result.put("success", false);
            result.put("message", "用户名或密码错误");
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(result);
        }
    }
    
    // 获取所有用户
    @GetMapping("/users")
    public ResponseEntity<?> getAllUsers() {
        try {
            List<User> users = userRepository.findAll();
            Map<String, Object> result = new HashMap<>();
            result.put("success", true);
            result.put("users", users);
            return ResponseEntity.ok(result);
        } catch (Exception e) {
            Map<String, Object> result = new HashMap<>();
            result.put("success", false);
            result.put("message", "获取用户列表失败: " + e.getMessage());
            return ResponseEntity.ok(result);
        }
    }
    
    // 获取所有商家
    @GetMapping("/merchants")
    public ResponseEntity<?> getAllMerchants() {
        try {
            List<Merchant> merchants = merchantRepository.findAll();
            Map<String, Object> result = new HashMap<>();
            result.put("success", true);
            result.put("merchants", merchants);
            return ResponseEntity.ok(result);
        } catch (Exception e) {
            Map<String, Object> result = new HashMap<>();
            result.put("success", false);
            result.put("message", "获取商家列表失败: " + e.getMessage());
            return ResponseEntity.ok(result);
        }
    }
    
    // 获取所有店铺
    @GetMapping("/shops")
    public ResponseEntity<?> getAllShops() {
        try {
            List<Shop> shops = shopRepository.findAll();
            Map<String, Object> result = new HashMap<>();
            result.put("success", true);
            result.put("shops", shops);
            return ResponseEntity.ok(result);
        } catch (Exception e) {
            Map<String, Object> result = new HashMap<>();
            result.put("success", false);
            result.put("message", "获取店铺列表失败: " + e.getMessage());
            return ResponseEntity.ok(result);
        }
    }
    
    // 获取所有订单（包括用户订单和砍价订单）
    @GetMapping("/orders")
    public ResponseEntity<?> getAllOrders() {
        try {
            List<UserOrder> userOrders = userOrderRepository.findAll();
            List<BargainRequest> bargainRequests = bargainRequestRepository.findAll();
            
            Map<String, Object> result = new HashMap<>();
            result.put("success", true);
            result.put("userOrders", userOrders);
            result.put("bargainRequests", bargainRequests);
            return ResponseEntity.ok(result);
        } catch (Exception e) {
            Map<String, Object> result = new HashMap<>();
            result.put("success", false);
            result.put("message", "获取订单列表失败: " + e.getMessage());
            return ResponseEntity.ok(result);
        }
    }
    
    // 获取所有反馈
    @GetMapping("/feedbacks")
    public ResponseEntity<?> getAllFeedbacks() {
        try {
            List<Feedback> feedbacks = feedbackRepository.findAll();
            Map<String, Object> result = new HashMap<>();
            result.put("success", true);
            result.put("feedbacks", feedbacks);
            return ResponseEntity.ok(result);
        } catch (Exception e) {
            Map<String, Object> result = new HashMap<>();
            result.put("success", false);
            result.put("message", "获取反馈列表失败: " + e.getMessage());
            return ResponseEntity.ok(result);
        }
    }
    
    // 重置用户密码
    @PostMapping("/users/{userId}/reset-password")
    public ResponseEntity<?> resetUserPassword(@PathVariable Long userId) {
        Map<String, Object> response = new HashMap<>();
        try {
            User user = userRepository.findById(userId).orElse(null);
            if (user == null) {
                response.put("success", false);
                response.put("message", "用户不存在");
                return ResponseEntity.ok(response);
            }
            user.setPassword("123456");
            userRepository.save(user);
            response.put("success", true);
            response.put("message", "用户密码重置成功");
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            response.put("success", false);
            response.put("message", "重置用户密码失败: " + e.getMessage());
            return ResponseEntity.ok(response);
        }
    }
    
    // 封禁用户
    @PostMapping("/users/{userId}/ban")
    public ResponseEntity<?> banUser(@PathVariable Long userId) {
        Map<String, Object> response = new HashMap<>();
        try {
            User user = userRepository.findById(userId).orElse(null);
            if (user == null) {
                response.put("success", false);
                response.put("message", "用户不存在");
                return ResponseEntity.ok(response);
            }
            user.setStatus("banned");
            userRepository.save(user);
            response.put("success", true);
            response.put("message", "用户封禁成功");
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            response.put("success", false);
            response.put("message", "封禁用户失败: " + e.getMessage());
            return ResponseEntity.ok(response);
        }
    }
    
    // 解封用户
    @PostMapping("/users/{userId}/unban")
    public ResponseEntity<?> unbanUser(@PathVariable Long userId) {
        Map<String, Object> response = new HashMap<>();
        try {
            User user = userRepository.findById(userId).orElse(null);
            if (user == null) {
                response.put("success", false);
                response.put("message", "用户不存在");
                return ResponseEntity.ok(response);
            }
            user.setStatus("normal");
            userRepository.save(user);
            response.put("success", true);
            response.put("message", "用户解封成功");
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            response.put("success", false);
            response.put("message", "解封用户失败: " + e.getMessage());
            return ResponseEntity.ok(response);
        }
    }
    
    // 重置商家密码
    @PostMapping("/merchants/{merchantId}/reset-password")
    public ResponseEntity<?> resetMerchantPassword(@PathVariable Long merchantId) {
        Map<String, Object> response = new HashMap<>();
        try {
            Merchant merchant = merchantRepository.findById(merchantId).orElse(null);
            if (merchant == null) {
                response.put("success", false);
                response.put("message", "商家不存在");
                return ResponseEntity.ok(response);
            }
            merchant.setPassword("123456");
            merchantRepository.save(merchant);
            response.put("success", true);
            response.put("message", "商家密码重置成功");
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            response.put("success", false);
            response.put("message", "重置商家密码失败: " + e.getMessage());
            return ResponseEntity.ok(response);
        }
    }
    
    // 封禁商家
    @PostMapping("/merchants/{merchantId}/ban")
    public ResponseEntity<?> banMerchant(@PathVariable Long merchantId) {
        Map<String, Object> response = new HashMap<>();
        try {
            Merchant merchant = merchantRepository.findById(merchantId).orElse(null);
            if (merchant == null) {
                response.put("success", false);
                response.put("message", "商家不存在");
                return ResponseEntity.ok(response);
            }
            merchant.setStatus("banned");
            merchantRepository.save(merchant);
            response.put("success", true);
            response.put("message", "商家封禁成功");
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            response.put("success", false);
            response.put("message", "封禁商家失败: " + e.getMessage());
            return ResponseEntity.ok(response);
        }
    }
    
    // 解封商家
    @PostMapping("/merchants/{merchantId}/unban")
    public ResponseEntity<?> unbanMerchant(@PathVariable Long merchantId) {
        Map<String, Object> response = new HashMap<>();
        try {
            Merchant merchant = merchantRepository.findById(merchantId).orElse(null);
            if (merchant == null) {
                response.put("success", false);
                response.put("message", "商家不存在");
                return ResponseEntity.ok(response);
            }
            merchant.setStatus("normal");
            merchantRepository.save(merchant);
            response.put("success", true);
            response.put("message", "商家解封成功");
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            response.put("success", false);
            response.put("message", "解封商家失败: " + e.getMessage());
            return ResponseEntity.ok(response);
        }
    }
} 