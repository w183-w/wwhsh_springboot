package demo.service;

import demo.model.User;
import demo.model.UserOrder;
import demo.model.Feedback;
import demo.model.BargainRequest;
import demo.repository.UserRepository;
import demo.repository.UserOrderRepository;
import demo.repository.FeedbackRepository;
import demo.repository.BargainRequestRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import java.util.HashMap;
import java.util.Map;
import java.util.List;

@Service
public class UserService {
    @Autowired
    private UserRepository userRepository;
    
    @Autowired
    private UserOrderRepository userOrderRepository;
    
    @Autowired
    private FeedbackRepository feedbackRepository;
    
    @Autowired
    private BargainRequestRepository bargainRequestRepository;

    public User register(User user) {
        System.out.println("注册用户信息：" +
            " gender=" + user.getGender() +
            ", phone=" + user.getPhone() +
            ", username=" + user.getUsername() +
            ", password=" + user.getPassword());
        User savedUser = userRepository.save(user);
        System.out.println("保存到数据库后的用户ID：" + savedUser.getId());
        return savedUser;
    }

    public User login(String username, String password) {
        User user = userRepository.findByUsername(username);
        System.out.println("查到的用户: " + user);
        if (user != null) {
            System.out.println("数据库密码: [" + user.getPassword() + "], 输入密码: [" + password + "]");
        }
        if (user != null && user.getPassword().equals(password)) {
            return user; // 登录成功
        }
        return null; // 登录失败
    }
    
    public User updateUser(User user) {
        return userRepository.save(user);
    }
    
    public User getUserById(Long userId) {
        return userRepository.findById(userId).orElse(null);
    }
    
    public Map<String, Object> getUserStats(Long userId) {
        Map<String, Object> stats = new HashMap<>();
        
        // 获取用户订单统计
        List<UserOrder> userOrders = userOrderRepository.findByUserIdOrderByCreateTimeDesc(userId);
        long totalOrders = userOrders.size();
        long completedOrders = userOrders.stream()
            .filter(order -> "completed".equals(order.getStatus()))
            .count();
        long pendingOrders = userOrders.stream()
            .filter(order -> "pending".equals(order.getStatus()))
            .count();
        
        // 计算总返现金额 - 基于实际支付金额和返现规则
        double totalRebate = userOrders.stream()
            .filter(order -> "completed".equals(order.getStatus()) && order.getActualPaidAmount() != null)
            .mapToDouble(order -> calculateRebateForOrder(order))
            .sum();
        
        // 获取反馈统计
        List<Feedback> feedbacks = feedbackRepository.findByUserIdOrderByCreateTimeDesc(userId);
        long totalFeedbacks = feedbacks.size();
        long approvedFeedbacks = feedbacks.stream()
            .filter(feedback -> "approved".equals(feedback.getStatus()))
            .count();
        
        // 获取砍价统计
        List<BargainRequest> bargainRequests = bargainRequestRepository.findByUserIdOrderByBargainTimeDesc(userId);
        long totalBargains = bargainRequests.size();
        long successfulBargains = bargainRequests.stream()
            .filter(bargain -> "ACCEPTED".equals(bargain.getStatus()))
            .count();
        
        // 计算用户等级（基于订单数量）
        String userLevel = calculateUserLevel(totalOrders);
        int nextLevelProgress = calculateNextLevelProgress(totalOrders);
        
        stats.put("totalOrders", totalOrders);
        stats.put("completedOrders", completedOrders);
        stats.put("pendingOrders", pendingOrders);
        stats.put("totalRebate", Math.round(totalRebate * 100.0) / 100.0);
        stats.put("withdrawablePoints", Math.round(totalRebate * 100.0) / 100.0); // 可提现积分等于总返现金额
        stats.put("totalFeedbacks", totalFeedbacks);
        stats.put("approvedFeedbacks", approvedFeedbacks);
        stats.put("totalBargains", totalBargains);
        stats.put("successfulBargains", successfulBargains);
        stats.put("userLevel", userLevel);
        stats.put("nextLevelProgress", nextLevelProgress);
        stats.put("teamMembers", 0); // 暂时设为0，后续可以扩展邀请系统
        stats.put("teamOrders", 0); // 暂时设为0
        
        return stats;
    }
    
    private String calculateUserLevel(long totalOrders) {
        if (totalOrders >= 100) return "V5";
        if (totalOrders >= 50) return "V4";
        if (totalOrders >= 20) return "V3";
        if (totalOrders >= 10) return "V2";
        return "V1";
    }
    
    private int calculateNextLevelProgress(long totalOrders) {
        if (totalOrders >= 100) return 100; // 已达到最高等级
        if (totalOrders >= 50) return (int) ((totalOrders - 50) * 2); // V4到V5需要50单
        if (totalOrders >= 20) return (int) ((totalOrders - 20) * 3.33); // V3到V4需要30单
        if (totalOrders >= 10) return (int) ((totalOrders - 10) * 10); // V2到V3需要10单
        return (int) (totalOrders * 10); // V1到V2需要10单
    }
    
    public Map<String, Object> processWithdraw(Long userId, Double amount, String withdrawMethod, String accountInfo, String realName) {
        Map<String, Object> result = new HashMap<>();
        
        try {
            // 获取用户当前可提现积分
            Map<String, Object> userStats = getUserStats(userId);
            Double currentWithdrawablePoints = (Double) userStats.get("withdrawablePoints");
            
            if (currentWithdrawablePoints == null || currentWithdrawablePoints < amount) {
                result.put("success", false);
                result.put("message", "可提现积分不足");
                return result;
            }
            
            if (amount <= 0) {
                result.put("success", false);
                result.put("message", "提现金额必须大于0");
                return result;
            }
            
            // 这里可以添加提现记录到数据库的逻辑
            // 暂时只是模拟提现成功
            
            result.put("success", true);
            result.put("message", "提现申请已提交，预计1-3个工作日到账");
            result.put("withdrawAmount", amount);
            result.put("withdrawMethod", withdrawMethod);
            result.put("accountInfo", accountInfo);
            result.put("realName", realName);
            
            System.out.println("用户" + userId + "申请提现：" + amount + "元，提现方式：" + withdrawMethod + "，账户信息：" + accountInfo + "，真实姓名：" + realName);
            
        } catch (Exception e) {
            result.put("success", false);
            result.put("message", "提现处理失败：" + e.getMessage());
        }
        
        return result;
    }
    
    /**
     * 根据返现规则计算单个订单的返现金额
     */
    private double calculateRebateForOrder(UserOrder order) {
        if (order.getActualPaidAmount() == null || order.getRebateRule() == null) {
            return 0.0;
        }
        
        String rebateRule = order.getRebateRule();
        double actualPaid = order.getActualPaidAmount();
        
        // 解析返现规则
        if (rebateRule.contains("反")) {
            // 格式：200反188 或 300反238
            String[] parts = rebateRule.split("反");
            if (parts.length == 2) {
                try {
                    double originalPrice = Double.parseDouble(parts[0]);
                    double rebatePrice = Double.parseDouble(parts[1]);
                    double rebateAmount = originalPrice - rebatePrice;
                    
                    // 如果实际支付金额等于或小于返现后价格，返现金额为原价减返现后价格
                    if (actualPaid <= rebatePrice) {
                        return rebateAmount;
                    } else {
                        // 如果实际支付金额高于返现后价格，返现金额为原价减实际支付金额
                        return Math.max(0, originalPrice - actualPaid);
                    }
                } catch (NumberFormatException e) {
                    System.out.println("返现规则格式错误: " + rebateRule);
                    return 0.0;
                }
            }
        } else if (rebateRule.contains("%")) {
            // 格式：33%
            try {
                String percentageStr = rebateRule.replace("%", "");
                double percentage = Double.parseDouble(percentageStr) / 100.0;
                return actualPaid * percentage;
            } catch (NumberFormatException e) {
                System.out.println("返现规则格式错误: " + rebateRule);
                return 0.0;
            }
        }
        
        return 0.0;
    }
} 