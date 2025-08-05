package demo.controller;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.web.bind.annotation.*;
import org.springframework.stereotype.Controller;

import java.util.HashMap;
import java.util.Map;
import java.util.List;

@RestController
@RequestMapping("/api/test")
@CrossOrigin(origins = {"http://localhost:8080", "http://127.0.0.1:8080", "http://localhost:8081", "http://127.0.0.1:8081", "http://localhost:3000", "http://127.0.0.1:3000", "http://localhost:8000", "http://127.0.0.1:8000"})
public class TestController {
    
    @Autowired
    private JdbcTemplate jdbcTemplate;
    
    @GetMapping("/health")
    public ResponseEntity<Map<String, Object>> healthCheck() {
        Map<String, Object> response = new HashMap<>();
        try {
            // 测试数据库连接
            jdbcTemplate.execute("SELECT 1");
            response.put("success", true);
            response.put("message", "应用运行正常，数据库连接成功");
            response.put("timestamp", System.currentTimeMillis());
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            response.put("success", false);
            response.put("message", "数据库连接失败: " + e.getMessage());
            response.put("error", e.toString());
            return ResponseEntity.status(500).body(response);
        }
    }
    
    @GetMapping("/tables")
    public ResponseEntity<Map<String, Object>> checkTables() {
        Map<String, Object> response = new HashMap<>();
        try {
            // 检查所有表
            List<String> tables = jdbcTemplate.queryForList(
                "SHOW TABLES", String.class);
            
            response.put("success", true);
            response.put("message", "数据库表检查完成");
            response.put("tables", tables);
            response.put("tableCount", tables.size());
            
            // 检查每个表的记录数
            Map<String, Integer> tableCounts = new HashMap<>();
            for (String table : tables) {
                try {
                    Integer count = jdbcTemplate.queryForObject(
                        "SELECT COUNT(*) FROM " + table, Integer.class);
                    tableCounts.put(table, count);
                } catch (Exception e) {
                    tableCounts.put(table, -1); // 表示查询失败
                }
            }
            response.put("tableCounts", tableCounts);
            
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            response.put("success", false);
            response.put("message", "检查表失败: " + e.getMessage());
            response.put("error", e.toString());
            return ResponseEntity.status(500).body(response);
        }
    }
    
    @GetMapping("/user-orders")
    public ResponseEntity<Map<String, Object>> checkUserOrders() {
        Map<String, Object> response = new HashMap<>();
        try {
            // 检查user_orders表结构
            List<Map<String, Object>> columns = jdbcTemplate.queryForList(
                "DESCRIBE user_orders");
            
            // 检查记录数
            Integer count = jdbcTemplate.queryForObject(
                "SELECT COUNT(*) FROM user_orders", Integer.class);
            
            // 获取前5条记录
            List<Map<String, Object>> records = jdbcTemplate.queryForList(
                "SELECT * FROM user_orders LIMIT 5");
            
            response.put("success", true);
            response.put("message", "user_orders表检查完成");
            response.put("columns", columns);
            response.put("recordCount", count);
            response.put("sampleRecords", records);
            
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            response.put("success", false);
            response.put("message", "检查user_orders表失败: " + e.getMessage());
            response.put("error", e.toString());
            return ResponseEntity.status(500).body(response);
        }
    }
    
    @GetMapping("/feedbacks")
    public ResponseEntity<Map<String, Object>> checkFeedbacks() {
        Map<String, Object> response = new HashMap<>();
        try {
            // 检查feedbacks表结构
            List<Map<String, Object>> columns = jdbcTemplate.queryForList(
                "DESCRIBE feedbacks");
            
            // 检查记录数
            Integer count = jdbcTemplate.queryForObject(
                "SELECT COUNT(*) FROM feedbacks", Integer.class);
            
            // 获取前5条记录
            List<Map<String, Object>> records = jdbcTemplate.queryForList(
                "SELECT * FROM feedbacks LIMIT 5");
            
            response.put("success", true);
            response.put("message", "feedbacks表检查完成");
            response.put("columns", columns);
            response.put("recordCount", count);
            response.put("sampleRecords", records);
            
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            response.put("success", false);
            response.put("message", "检查feedbacks表失败: " + e.getMessage());
            response.put("error", e.toString());
            return ResponseEntity.status(500).body(response);
        }
    }
    
    @PostMapping("/create-test-order")
    public ResponseEntity<Map<String, Object>> createTestOrder() {
        Map<String, Object> response = new HashMap<>();
        try {
            String orderNo = "TEST_" + System.currentTimeMillis();
            
            // 插入测试订单
            jdbcTemplate.update(
                "INSERT INTO user_orders (order_no, user_id, activity_type, shop_name, package_name, package_desc, original_price, current_price, status, need_feedback, rebate_rule, feedback_submitted, create_time, update_time) " +
                "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, NOW(), NOW())",
                orderNo, 1, "takeout", "测试商家", "测试套餐", "这是一个测试订单", 100.0, 80.0, "pending", true, "满100减20", false
            );
            
            response.put("success", true);
            response.put("message", "测试订单创建成功");
            response.put("orderNo", orderNo);
            
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            response.put("success", false);
            response.put("message", "创建测试订单失败: " + e.getMessage());
            response.put("error", e.toString());
            return ResponseEntity.status(500).body(response);
        }
    }
    
    @PostMapping("/create-test-feedback")
    public ResponseEntity<Map<String, Object>> createTestFeedback() {
        Map<String, Object> response = new HashMap<>();
        try {
            String orderNo = "TEST_" + System.currentTimeMillis();
            
            // 插入测试反馈
            jdbcTemplate.update(
                "INSERT INTO feedbacks (order_id, order_no, user_id, shop_name, activity_type, content, file_name, status, submit_time, create_time, update_time) " +
                "VALUES (?, ?, ?, ?, ?, ?, ?, ?, NOW(), NOW(), NOW())",
                1, orderNo, 1, "测试商家", "takeout", "这是一个测试反馈内容", null, "pending"
            );
            
            response.put("success", true);
            response.put("message", "测试反馈创建成功");
            response.put("orderNo", orderNo);
            
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            response.put("success", false);
            response.put("message", "创建测试反馈失败: " + e.getMessage());
            response.put("error", e.toString());
            return ResponseEntity.status(500).body(response);
        }
    }
} 