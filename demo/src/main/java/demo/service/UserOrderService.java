package demo.service;

import demo.model.UserOrder;
import demo.repository.UserOrderRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Service
public class UserOrderService {
    
    @Autowired
    private UserOrderRepository userOrderRepository;
    
    // 创建订单
    public UserOrder createOrder(UserOrder order) {
        try {
            // 确保时间字段不为空
            if (order.getCreateTime() == null) {
                order.setCreateTime(LocalDateTime.now());
            }
            if (order.getUpdateTime() == null) {
                order.setUpdateTime(LocalDateTime.now());
            }
            
            // 确保必填字段不为空
            if (order.getOrderNo() == null || order.getOrderNo().trim().isEmpty()) {
                throw new IllegalArgumentException("订单号不能为空");
            }
            if (order.getUserId() == null) {
                throw new IllegalArgumentException("用户ID不能为空");
            }
            if (order.getActivityType() == null || order.getActivityType().trim().isEmpty()) {
                throw new IllegalArgumentException("活动类型不能为空");
            }
            if (order.getShopName() == null || order.getShopName().trim().isEmpty()) {
                throw new IllegalArgumentException("商铺名称不能为空");
            }
            if (order.getStatus() == null || order.getStatus().trim().isEmpty()) {
                order.setStatus("pending"); // 设置默认状态
            }
            
            return userOrderRepository.save(order);
        } catch (Exception e) {
            throw new RuntimeException("创建订单失败: " + e.getMessage(), e);
        }
    }
    
    // 根据ID查找订单
    public Optional<UserOrder> findById(Long id) {
        return userOrderRepository.findById(id);
    }
    
    // 根据订单号查找订单
    public UserOrder findByOrderNo(String orderNo) {
        return userOrderRepository.findByOrderNo(orderNo);
    }
    
    // 根据用户ID查找所有订单
    public List<UserOrder> findByUserId(Long userId) {
        return userOrderRepository.findByUserIdOrderByCreateTimeDesc(userId);
    }
    
    // 根据用户ID和状态查找订单
    public List<UserOrder> findByUserIdAndStatus(Long userId, String status) {
        return userOrderRepository.findByUserIdAndStatusOrderByCreateTimeDesc(userId, status);
    }
    
    // 根据用户ID和活动类型查找订单
    public List<UserOrder> findByUserIdAndActivityType(Long userId, String activityType) {
        return userOrderRepository.findByUserIdAndActivityTypeOrderByCreateTimeDesc(userId, activityType);
    }
    
    // 更新订单
    public UserOrder updateOrder(UserOrder order) {
        try {
            System.out.println("开始更新订单: " + order.getOrderNo());
            System.out.println("更新前状态: " + order.getStatus());
            System.out.println("更新前下单时间: " + order.getOrderTime());
            System.out.println("更新前创建时间: " + order.getCreateTime());
            
            // 获取现有订单
            UserOrder existingOrder = userOrderRepository.findById(order.getId()).orElse(null);
            if (existingOrder == null) {
                throw new IllegalArgumentException("订单不存在: " + order.getId());
            }
            
            // 如果createTime为null，使用现有订单的createTime
            if (order.getCreateTime() == null) {
                order.setCreateTime(existingOrder.getCreateTime());
                System.out.println("从数据库获取创建时间: " + order.getCreateTime());
            }
            
            // 设置更新时间
            order.setUpdateTime(LocalDateTime.now());
            
            // 如果订单状态变为confirmed且orderTime为空，设置orderTime
            if ("confirmed".equals(order.getStatus()) && order.getOrderTime() == null) {
                order.setOrderTime(LocalDateTime.now());
                System.out.println("设置下单时间: " + order.getOrderTime());
            }
            
            // 验证必要字段
            if (order.getOrderNo() == null || order.getOrderNo().trim().isEmpty()) {
                throw new IllegalArgumentException("订单号不能为空");
            }
            if (order.getUserId() == null) {
                throw new IllegalArgumentException("用户ID不能为空");
            }
            if (order.getStatus() == null || order.getStatus().trim().isEmpty()) {
                throw new IllegalArgumentException("订单状态不能为空");
            }
            if (order.getCreateTime() == null) {
                throw new IllegalArgumentException("创建时间不能为空");
            }
            
            // 记录更新日志
            System.out.println("正在更新订单: " + order.getOrderNo() + 
                             ", 状态: " + order.getStatus() + 
                             ", 下单时间: " + order.getOrderTime() + 
                             ", 更新时间: " + order.getUpdateTime() + 
                             ", 创建时间: " + order.getCreateTime());
            
            UserOrder updatedOrder = userOrderRepository.save(order);
            
            System.out.println("✅ 订单更新成功: " + updatedOrder.getOrderNo() + 
                             ", 新状态: " + updatedOrder.getStatus() + 
                             ", 新下单时间: " + updatedOrder.getOrderTime() + 
                             ", 新创建时间: " + updatedOrder.getCreateTime());
            
            return updatedOrder;
        } catch (Exception e) {
            System.err.println("❌ 订单更新失败: " + e.getMessage());
            System.err.println("错误类型: " + e.getClass().getSimpleName());
            e.printStackTrace();
            throw new RuntimeException("更新订单失败: " + e.getMessage(), e);
        }
    }
    
    // 删除订单
    public void deleteOrder(Long id) {
        userOrderRepository.deleteById(id);
    }
    
    // 根据订单号删除订单
    public void deleteByOrderNo(String orderNo) {
        UserOrder order = userOrderRepository.findByOrderNo(orderNo);
        if (order != null) {
            userOrderRepository.delete(order);
        }
    }
    
    // 检查订单号是否存在
    public boolean existsByOrderNo(String orderNo) {
        return userOrderRepository.existsByOrderNo(orderNo);
    }
    
    // 获取所有订单
    public List<UserOrder> findAll() {
        try {
            return userOrderRepository.findAll();
        } catch (Exception e) {
            throw new RuntimeException("获取所有订单失败: " + e.getMessage(), e);
        }
    }
    
    // 根据用户ID获取所有订单（包括砍价订单）
    public List<UserOrder> findAllOrdersByUserId(Long userId) {
        return userOrderRepository.findAllOrdersByUserId(userId);
    }
    
    // 更新订单实付金额和截图
    public UserOrder updateOrderPayment(String orderNo, Double actualPaidAmount, String paymentScreenshot) {
        try {
            UserOrder order = userOrderRepository.findByOrderNo(orderNo);
            if (order == null) {
                throw new IllegalArgumentException("订单不存在: " + orderNo);
            }
            
            order.setActualPaidAmount(actualPaidAmount);
            order.setPaymentScreenshot(paymentScreenshot);
            order.setUpdateTime(LocalDateTime.now());
            
            System.out.println("更新订单支付信息: " + orderNo + ", 实付金额: " + actualPaidAmount + ", 截图: " + paymentScreenshot);
            
            return userOrderRepository.save(order);
        } catch (Exception e) {
            throw new RuntimeException("更新订单支付信息失败: " + e.getMessage(), e);
        }
    }
} 