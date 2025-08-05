package demo.service;

import demo.model.BargainActivity;
import demo.model.BargainRequest;
import demo.repository.BargainActivityRepository;
import demo.repository.BargainRequestRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
public class BargainRequestService {
    
    @Autowired
    private BargainRequestRepository bargainRequestRepository;
    
    @Autowired
    private BargainActivityRepository bargainActivityRepository;
    
    /**
     * 提交砍价请求
     */
    public BargainRequest submitBargainRequest(Long bargainActivityId, Long userId, String userName, 
                                             String userPhone, BigDecimal bargainAmount) {
        // 获取砍价活动信息
        BargainActivity activity = bargainActivityRepository.findById(bargainActivityId)
                .orElseThrow(() -> new RuntimeException("砍价活动不存在"));
        
        // 验证砍价金额
        if (bargainAmount.compareTo(activity.getCurrentPrice()) >= 0) {
            throw new RuntimeException("砍价金额不能大于等于当前价格");
        }
        
        BigDecimal maxBargainAmount = activity.getOriginalPrice().multiply(new BigDecimal("0.5"));
        if (bargainAmount.compareTo(maxBargainAmount) > 0) {
            throw new RuntimeException("砍价金额不能超过原价的50%");
        }
        
        // 生成订单号
        String orderNo = generateOrderNo();
        
        // 计算请求价格
        BigDecimal requestedPrice = activity.getCurrentPrice().subtract(bargainAmount);
        
        // 创建砍价请求
        BargainRequest request = new BargainRequest();
        request.setOrderNo(orderNo);
        request.setBargainActivityId(bargainActivityId);
        request.setUserId(userId);
        request.setUserName(userName);
        request.setUserPhone(userPhone);
        request.setBargainAmount(bargainAmount);
        request.setOriginalPrice(activity.getOriginalPrice());
        request.setCurrentPrice(activity.getCurrentPrice());
        request.setRequestedPrice(requestedPrice);
        request.setStatus(BargainRequest.BargainStatus.PENDING);
        request.setBargainTime(LocalDateTime.now());
        request.setCreatedAt(LocalDateTime.now());
        request.setUpdatedAt(LocalDateTime.now());
        
        return bargainRequestRepository.save(request);
    }
    
    /**
     * 商家处理砍价请求
     */
    public BargainRequest processBargainRequest(Long requestId, BargainRequest.BargainStatus status, String replyNote) {
        BargainRequest request = bargainRequestRepository.findById(requestId)
                .orElseThrow(() -> new RuntimeException("砍价请求不存在"));
        
        request.setStatus(status);
        request.setMerchantReplyTime(LocalDateTime.now());
        request.setMerchantReplyNote(replyNote);
        request.setUpdatedAt(LocalDateTime.now());
        
        return bargainRequestRepository.save(request);
    }
    
    /**
     * 获取商家的砍价请求列表
     */
    public List<BargainRequest> getMerchantBargainRequests(Long merchantId) {
        System.out.println("=== 开始查询商家砍价请求，商家ID: " + merchantId + " ===");
        
        // 直接使用Repository的findByMerchantId方法
        List<BargainRequest> requests = bargainRequestRepository.findByMerchantId(merchantId);
        System.out.println("找到砍价请求数量: " + requests.size());
        
        // 填充砍价活动信息
        for (BargainRequest request : requests) {
            BargainActivity activity = bargainActivityRepository.findById(request.getBargainActivityId()).orElse(null);
            if (activity != null) {
                request.setShopName(activity.getShopName());
                request.setPackageName(activity.getPackageName());
                request.setPackageDesc(activity.getPackageDesc());
            }
        }
        
        System.out.println("=== 查询完成，返回砍价请求数量: " + requests.size() + " ===");
        return requests;
    }
    
    /**
     * 获取用户的砍价请求列表
     */
    public List<BargainRequest> getUserBargainRequests(Long userId) {
        List<BargainRequest> requests = bargainRequestRepository.findByUserIdOrderByBargainTimeDesc(userId);
        
        // 填充砍价活动信息
        for (BargainRequest request : requests) {
            BargainActivity activity = bargainActivityRepository.findById(request.getBargainActivityId()).orElse(null);
            if (activity != null) {
                request.setShopName(activity.getShopName());
                request.setPackageName(activity.getPackageName());
                request.setPackageDesc(activity.getPackageDesc());
            }
        }
        
        return requests;
    }
    
    /**
     * 根据状态获取商家的砍价请求
     */
    public List<BargainRequest> getMerchantBargainRequestsByStatus(Long merchantId, BargainRequest.BargainStatus status) {
        List<BargainRequest> requests = bargainRequestRepository.findByMerchantIdAndStatus(merchantId, status);
        
        // 填充砍价活动信息
        for (BargainRequest request : requests) {
            BargainActivity activity = bargainActivityRepository.findById(request.getBargainActivityId()).orElse(null);
            if (activity != null) {
                request.setShopName(activity.getShopName());
                request.setPackageName(activity.getPackageName());
                request.setPackageDesc(activity.getPackageDesc());
            }
        }
        
        return requests;
    }
    
    /**
     * 生成订单号
     */
    private String generateOrderNo() {
        return "BG" + System.currentTimeMillis() + UUID.randomUUID().toString().substring(0, 8).toUpperCase();
    }
    
    /**
     * 删除商家的所有砍价请求
     */
    public int deleteAllMerchantBargainRequests(Long merchantId) {
        List<BargainRequest> requests = bargainRequestRepository.findByMerchantId(merchantId);
        int count = requests.size();
        bargainRequestRepository.deleteAll(requests);
        return count;
    }
} 