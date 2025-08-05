package demo.service;

import demo.model.BargainActivity;
import demo.repository.BargainActivityRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Service
public class BargainActivityService {
    
    @Autowired
    private BargainActivityRepository bargainActivityRepository;
    
    // 添加砍价活动
    public BargainActivity addBargainActivity(BargainActivity bargainActivity) {
        return bargainActivityRepository.save(bargainActivity);
    }
    
    // 根据ID查找砍价活动
    public Optional<BargainActivity> findById(Long id) {
        return bargainActivityRepository.findById(id);
    }
    
    // 根据商家ID查找活跃的砍价活动
    public List<BargainActivity> findByMerchantId(Long merchantId) {
        return bargainActivityRepository.findByMerchantIdAndStatusOrderByCreatedAtDesc(merchantId, "active");
    }
    
    // 查找所有活跃的砍价活动
    public List<BargainActivity> findAllActive() {
        return bargainActivityRepository.findByStatusOrderByCreatedAtDesc("active");
    }
    
    // 根据分类查找活跃的砍价活动
    public List<BargainActivity> findByCategory(String category) {
        return bargainActivityRepository.findByCategoryAndStatusOrderByCreatedAtDesc(category, "active");
    }
    
    // 根据关键词搜索砍价活动
    public List<BargainActivity> searchByKeyword(String keyword) {
        return bargainActivityRepository.searchByKeyword(keyword);
    }
    
    // 更新砍价活动
    public BargainActivity updateBargainActivity(BargainActivity bargainActivity) {
        return bargainActivityRepository.save(bargainActivity);
    }
    
    // 删除砍价活动（软删除）
    public void deleteBargainActivity(Long id) {
        Optional<BargainActivity> optional = bargainActivityRepository.findById(id);
        if (optional.isPresent()) {
            BargainActivity bargainActivity = optional.get();
            bargainActivity.setStatus("deleted");
            bargainActivityRepository.save(bargainActivity);
        }
    }
    
    // 根据商家ID统计活跃砍价活动数量
    public long countByMerchantId(Long merchantId) {
        return bargainActivityRepository.countByMerchantIdAndStatus(merchantId, "active");
    }
} 