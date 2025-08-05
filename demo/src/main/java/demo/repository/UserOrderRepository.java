package demo.repository;

import demo.model.UserOrder;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface UserOrderRepository extends JpaRepository<UserOrder, Long> {
    
    // 根据用户ID查找订单
    List<UserOrder> findByUserIdOrderByCreateTimeDesc(Long userId);
    
    // 根据用户ID和状态查找订单
    List<UserOrder> findByUserIdAndStatusOrderByCreateTimeDesc(Long userId, String status);
    
    // 根据订单号查找订单
    UserOrder findByOrderNo(String orderNo);
    
    // 根据用户ID和活动类型查找订单
    List<UserOrder> findByUserIdAndActivityTypeOrderByCreateTimeDesc(Long userId, String activityType);
    
    // 根据用户ID和商家名称查找订单
    List<UserOrder> findByUserIdAndShopNameOrderByCreateTimeDesc(Long userId, String shopName);
    
    // 自定义查询：根据用户ID查找所有订单（包括砍价订单）
    @Query("SELECT uo FROM UserOrder uo WHERE uo.userId = :userId ORDER BY uo.createTime DESC")
    List<UserOrder> findAllOrdersByUserId(@Param("userId") Long userId);
    
    // 检查订单号是否存在
    boolean existsByOrderNo(String orderNo);
} 