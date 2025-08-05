package demo.repository;

import demo.model.BargainActivity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface BargainActivityRepository extends JpaRepository<BargainActivity, Long> {
    
    // 根据商家ID查找砍价活动
    List<BargainActivity> findByMerchantIdAndStatusOrderByCreatedAtDesc(Long merchantId, String status);
    
    // 查找所有活跃的砍价活动
    List<BargainActivity> findByStatusOrderByCreatedAtDesc(String status);
    
    // 根据分类查找活跃的砍价活动
    List<BargainActivity> findByCategoryAndStatusOrderByCreatedAtDesc(String category, String status);
    
    // 根据商家ID查找所有砍价活动（包括非活跃的）
    List<BargainActivity> findByMerchantIdOrderByCreatedAtDesc(Long merchantId);
    
    // 根据关键词搜索砍价活动
    @Query("SELECT ba FROM BargainActivity ba WHERE ba.status = 'active' AND " +
           "(ba.shopName LIKE %:keyword% OR ba.packageName LIKE %:keyword%)")
    List<BargainActivity> searchByKeyword(@Param("keyword") String keyword);
    
    // 根据商家ID和状态统计数量
    long countByMerchantIdAndStatus(Long merchantId, String status);
} 