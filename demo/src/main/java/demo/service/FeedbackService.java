package demo.service;

import demo.model.Feedback;
import demo.model.UserOrder;
import demo.repository.FeedbackRepository;
import demo.repository.UserOrderRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Service
public class FeedbackService {
    
    @Autowired
    private FeedbackRepository feedbackRepository;
    
    @Autowired
    private UserOrderRepository userOrderRepository;
    
    // 创建反馈
    public Feedback createFeedback(Feedback feedback) {
        feedback.setCreateTime(LocalDateTime.now());
        feedback.setUpdateTime(LocalDateTime.now());
        feedback.setSubmitTime(LocalDateTime.now());
        feedback.setStatus("pending");
        
        Feedback savedFeedback = feedbackRepository.save(feedback);
        
        // 同时更新订单表中的反馈状态
        updateOrderFeedbackStatus(feedback.getOrderNo(), "submitted");
        
        return savedFeedback;
    }
    
    // 根据ID查找反馈
    public Optional<Feedback> findById(Long id) {
        return feedbackRepository.findById(id);
    }
    
    // 获取所有反馈
    public List<Feedback> findAll() {
        return feedbackRepository.findAll();
    }
    
    // 根据状态查找反馈
    public List<Feedback> findByStatus(String status) {
        return feedbackRepository.findByStatusOrderByCreateTimeDesc(status);
    }
    
    // 根据用户ID查找反馈
    public List<Feedback> findByUserId(Long userId) {
        return feedbackRepository.findByUserIdOrderByCreateTimeDesc(userId);
    }
    
    // 根据订单ID查找反馈
    public List<Feedback> findByOrderId(Long orderId) {
        return feedbackRepository.findByOrderIdOrderByCreateTimeDesc(orderId);
    }
    
    // 根据订单号查找反馈
    public List<Feedback> findByOrderNo(String orderNo) {
        return feedbackRepository.findByOrderNoOrderByCreateTimeDesc(orderNo);
    }
    
    // 根据商家名称查找反馈
    public List<Feedback> findByShopName(String shopName) {
        return feedbackRepository.findByShopNameOrderByCreateTimeDesc(shopName);
    }
    
    // 根据活动类型查找反馈
    public List<Feedback> findByActivityType(String activityType) {
        return feedbackRepository.findByActivityTypeOrderByCreateTimeDesc(activityType);
    }
    
    // 更新反馈
    public Feedback updateFeedback(Feedback feedback) {
        // 当用户修改反馈时，保持状态为"已驳回"，但标记为可重新审核
        feedback.setStatus("rejected");
        feedback.setUpdateTime(LocalDateTime.now());
        
        // 添加一个标记，表示这是用户重新提交的反馈
        feedback.setReviewNote("用户已重新提交反馈，请重新审核");
        
        System.out.println("用户修改反馈，订单号: " + feedback.getOrderNo() + 
                         ", 状态保持为: " + feedback.getStatus() + 
                         ", 标记为可重新审核");
        
        Feedback updatedFeedback = feedbackRepository.save(feedback);
        
        // 保持订单表中的反馈状态为"已驳回"
        updateOrderFeedbackStatus(feedback.getOrderNo(), "rejected");
        
        return updatedFeedback;
    }
    
    // 审核通过反馈
    public Feedback approveFeedback(Long id) {
        Optional<Feedback> optional = feedbackRepository.findById(id);
        if (optional.isPresent()) {
            Feedback feedback = optional.get();
            feedback.setStatus("approved");
            feedback.setReviewTime(LocalDateTime.now());
            feedback.setUpdateTime(LocalDateTime.now());
            
            // 同时更新订单表中的反馈状态
            updateOrderFeedbackStatus(feedback.getOrderNo(), "submitted");
            
            return feedbackRepository.save(feedback);
        }
        return null;
    }
    
    // 驳回反馈
    public Feedback rejectFeedback(Long id, String reason) {
        Optional<Feedback> optional = feedbackRepository.findById(id);
        if (optional.isPresent()) {
            Feedback feedback = optional.get();
            feedback.setStatus("rejected");
            feedback.setReviewNote(reason);
            feedback.setReviewTime(LocalDateTime.now());
            feedback.setUpdateTime(LocalDateTime.now());
            
            // 同时更新订单表中的反馈状态
            updateOrderFeedbackStatus(feedback.getOrderNo(), "rejected");
            
            return feedbackRepository.save(feedback);
        }
        return null;
    }
    
    // 更新订单表中的反馈状态
    private void updateOrderFeedbackStatus(String orderNo, String status) {
        try {
            UserOrder order = userOrderRepository.findByOrderNo(orderNo);
            if (order != null) {
                order.setFeedbackStatus(status);
                order.setUpdateTime(LocalDateTime.now());
                userOrderRepository.save(order);
                System.out.println("订单 " + orderNo + " 的反馈状态已更新为: " + status);
            }
        } catch (Exception e) {
            System.err.println("更新订单反馈状态失败: " + e.getMessage());
        }
    }
    
    // 删除反馈
    public void deleteFeedback(Long id) {
        feedbackRepository.deleteById(id);
    }
} 