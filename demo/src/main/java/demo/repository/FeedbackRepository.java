package demo.repository;

import demo.model.Feedback;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface FeedbackRepository extends JpaRepository<Feedback, Long> {
    
    // 根据状态查找反馈
    List<Feedback> findByStatusOrderByCreateTimeDesc(String status);
    
    // 根据用户ID查找反馈
    List<Feedback> findByUserIdOrderByCreateTimeDesc(Long userId);
    
    // 根据订单ID查找反馈
    List<Feedback> findByOrderIdOrderByCreateTimeDesc(Long orderId);
    
    // 根据订单号查找反馈
    List<Feedback> findByOrderNoOrderByCreateTimeDesc(String orderNo);
    
    // 根据商家名称查找反馈
    List<Feedback> findByShopNameOrderByCreateTimeDesc(String shopName);
    
    // 根据活动类型查找反馈
    List<Feedback> findByActivityTypeOrderByCreateTimeDesc(String activityType);
} 