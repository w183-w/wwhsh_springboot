package demo.controller;

import demo.model.UserOrder;
import demo.service.UserOrderService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/user-order")
@CrossOrigin(origins = {"http://localhost:8080", "http://127.0.0.1:8080", "http://localhost:8081", "http://127.0.0.1:8081", "http://localhost:3000", "http://127.0.0.1:3000", "http://localhost:8000", "http://127.0.0.1:8000"})
public class UserOrderController {
    
    @Autowired
    private UserOrderService userOrderService;
    
    // 创建订单
    @PostMapping("/create")
    public ResponseEntity<Map<String, Object>> createOrder(@RequestBody UserOrder order) {
        Map<String, Object> response = new HashMap<>();
        try {
            UserOrder savedOrder = userOrderService.createOrder(order);
            response.put("success", true);
            response.put("message", "订单创建成功");
            response.put("data", savedOrder);
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            response.put("success", false);
            response.put("message", "订单创建失败: " + e.getMessage());
            return ResponseEntity.badRequest().body(response);
        }
    }
    
    // 根据用户ID获取所有订单
    @GetMapping("/user/{userId}")
    public ResponseEntity<Map<String, Object>> getOrdersByUserId(@PathVariable Long userId) {
        Map<String, Object> response = new HashMap<>();
        try {
            List<UserOrder> orders = userOrderService.findByUserId(userId);
            response.put("success", true);
            response.put("message", "获取订单成功");
            response.put("data", orders);
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            response.put("success", false);
            response.put("message", "获取订单失败: " + e.getMessage());
            return ResponseEntity.badRequest().body(response);
        }
    }
    
    // 根据用户ID和状态获取订单
    @GetMapping("/user/{userId}/status/{status}")
    public ResponseEntity<Map<String, Object>> getOrdersByUserIdAndStatus(
            @PathVariable Long userId, 
            @PathVariable String status) {
        Map<String, Object> response = new HashMap<>();
        try {
            List<UserOrder> orders = userOrderService.findByUserIdAndStatus(userId, status);
            response.put("success", true);
            response.put("message", "获取订单成功");
            response.put("data", orders);
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            response.put("success", false);
            response.put("message", "获取订单失败: " + e.getMessage());
            return ResponseEntity.badRequest().body(response);
        }
    }
    
    // 根据订单号获取订单
    @GetMapping("/order-no/{orderNo}")
    public ResponseEntity<Map<String, Object>> getOrderByOrderNo(@PathVariable String orderNo) {
        Map<String, Object> response = new HashMap<>();
        try {
            UserOrder order = userOrderService.findByOrderNo(orderNo);
            if (order != null) {
                response.put("success", true);
                response.put("message", "获取订单成功");
                response.put("data", order);
                return ResponseEntity.ok(response);
            } else {
                response.put("success", false);
                response.put("message", "订单不存在");
                return ResponseEntity.notFound().build();
            }
        } catch (Exception e) {
            response.put("success", false);
            response.put("message", "获取订单失败: " + e.getMessage());
            return ResponseEntity.badRequest().body(response);
        }
    }
    
    // 更新订单
    @PutMapping("/update")
    public ResponseEntity<Map<String, Object>> updateOrder(@RequestBody UserOrder order) {
        Map<String, Object> response = new HashMap<>();
        try {
            System.out.println("更新订单请求数据: " + order);
            UserOrder updatedOrder = userOrderService.updateOrder(order);
            response.put("success", true);
            response.put("message", "订单更新成功");
            response.put("data", updatedOrder);
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            response.put("success", false);
            response.put("message", "订单更新失败: " + e.getMessage());
            return ResponseEntity.badRequest().body(response);
        }
    }
    
    // 更新订单实付金额和截图
    @PutMapping("/update-payment/{orderNo}")
    public ResponseEntity<Map<String, Object>> updateOrderPayment(
            @PathVariable String orderNo,
            @RequestBody Map<String, Object> request) {
        Map<String, Object> response = new HashMap<>();
        try {
            Double actualPaidAmount = Double.parseDouble(request.get("actualPaidAmount").toString());
            String paymentScreenshot = (String) request.get("paymentScreenshot");
            
            UserOrder updatedOrder = userOrderService.updateOrderPayment(orderNo, actualPaidAmount, paymentScreenshot);
            response.put("success", true);
            response.put("message", "支付信息更新成功");
            response.put("data", updatedOrder);
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            response.put("success", false);
            response.put("message", "支付信息更新失败: " + e.getMessage());
            return ResponseEntity.badRequest().body(response);
        }
    }
    
    // 删除订单
    @DeleteMapping("/{id}")
    public ResponseEntity<Map<String, Object>> deleteOrder(@PathVariable Long id) {
        Map<String, Object> response = new HashMap<>();
        try {
            userOrderService.deleteOrder(id);
            response.put("success", true);
            response.put("message", "订单删除成功");
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            response.put("success", false);
            response.put("message", "订单删除失败: " + e.getMessage());
            return ResponseEntity.badRequest().body(response);
        }
    }
    
    // 根据订单号删除订单
    @DeleteMapping("/order-no/{orderNo}")
    public ResponseEntity<Map<String, Object>> deleteOrderByOrderNo(@PathVariable String orderNo) {
        Map<String, Object> response = new HashMap<>();
        try {
            userOrderService.deleteByOrderNo(orderNo);
            response.put("success", true);
            response.put("message", "订单删除成功");
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            response.put("success", false);
            response.put("message", "订单删除失败: " + e.getMessage());
            return ResponseEntity.badRequest().body(response);
        }
    }
    
    // 获取所有订单
    @GetMapping("/all")
    public ResponseEntity<Map<String, Object>> getAllOrders() {
        Map<String, Object> response = new HashMap<>();
        try {
            List<UserOrder> orders = userOrderService.findAll();
            response.put("success", true);
            response.put("message", "获取所有订单成功");
            response.put("data", orders);
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            response.put("success", false);
            response.put("message", "获取所有订单失败: " + e.getMessage());
            return ResponseEntity.badRequest().body(response);
        }
    }
} 