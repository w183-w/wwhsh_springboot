package demo.repository;

import demo.model.BargainRequest;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface BargainRequestRepository extends JpaRepository<BargainRequest, Long> {
    
    // 根据商家ID查询砍价请求
    @Query("SELECT br FROM BargainRequest br JOIN BargainActivity ba ON br.bargainActivityId = ba.id " +
           "WHERE ba.merchantId = :merchantId " +
           "ORDER BY br.bargainTime DESC")
    List<BargainRequest> findByMerchantId(@Param("merchantId") Long merchantId);
    
    // 根据用户ID查询砍价请求
    List<BargainRequest> findByUserIdOrderByBargainTimeDesc(Long userId);
    
    // 根据砍价活动ID查询砍价请求
    List<BargainRequest> findByBargainActivityIdOrderByBargainTimeDesc(Long bargainActivityId);
    
    // 根据砍价活动ID列表查询砍价请求
    List<BargainRequest> findByBargainActivityIdInOrderByBargainTimeDesc(List<Long> bargainActivityIds);
    
    // 根据状态查询砍价请求
    List<BargainRequest> findByStatusOrderByBargainTimeDesc(BargainRequest.BargainStatus status);
    
    // 根据商家ID和状态查询砍价请求
    @Query("SELECT br FROM BargainRequest br JOIN BargainActivity ba ON br.bargainActivityId = ba.id " +
           "WHERE ba.merchantId = :merchantId AND br.status = :status " +
           "ORDER BY br.bargainTime DESC")
    List<BargainRequest> findByMerchantIdAndStatus(@Param("merchantId") Long merchantId, 
                                                   @Param("status") BargainRequest.BargainStatus status);
    
    // 根据订单号查询砍价请求
    BargainRequest findByOrderNo(String orderNo);
} 