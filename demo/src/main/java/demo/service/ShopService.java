package demo.service;

import demo.model.Shop;
import demo.model.Merchant;
import demo.repository.ShopRepository;
import demo.repository.MerchantRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import java.util.List;
import java.util.Arrays;

@Service
public class ShopService {
    @Autowired
    private ShopRepository shopRepository;
    
    @Autowired
    private MerchantRepository merchantRepository;
    
    public Shop addShop(Shop shop) {
        return shopRepository.save(shop);
    }
    
    public Shop updateShop(Shop shop) {
        return shopRepository.save(shop);
    }
    
    public void deleteShop(Long shopId) {
        shopRepository.deleteById(shopId);
    }
    
    public Shop getShopById(Long shopId) {
        return shopRepository.findById(shopId).orElse(null);
    }
    
    public List<Shop> getShopsByMerchant(Long merchantId) {
        return shopRepository.findByMerchantId(merchantId);
    }
    
    public List<Shop> getShopsByMerchant(Merchant merchant) {
        return shopRepository.findByMerchant(merchant);
    }
    
    public Shop findByNameAndMerchant(String name, Merchant merchant) {
        return shopRepository.findByNameAndMerchant(name, merchant);
    }

    public List<Shop> getAllShops() {
        return shopRepository.findAll();
    }
    
    /**
     * 刷新所有店铺的名额到原始数量
     * 实际重置数据库中的名额到原始数量
     */
    public int refreshQuotasForUser(Long userId) {
        // 获取所有店铺
        List<Shop> allShops = shopRepository.findAll();
        System.out.println("开始刷新店铺名额，总共找到 " + allShops.size() + " 个店铺");

        int refreshedCount = 0;
        for (Shop shop : allShops) {
            // 获取数据库中的原始数量
            int originalQuota = getOriginalQuotaForShop(shop);
            
            // 记录刷新前的状态
            System.out.println("店铺: " + shop.getName() + 
                             ", 活动类型: " + shop.getActivityType() + 
                             ", 当前名额: " + shop.getQuota() + 
                             ", 重置为: " + originalQuota);
            
            // 实际重置数据库中的名额
            shop.setQuota(originalQuota);
            shopRepository.save(shop);
            
            // 记录重置操作
            System.out.println("✅ 店铺名额已重置: " + shop.getName() + " -> " + originalQuota);
            refreshedCount++;
        }
        System.out.println("🎉 总共重置了 " + refreshedCount + " 个店铺的名额");
        return refreshedCount;
    }

    /**
     * 获取店铺的原始名额（数据库中的固定值）
     * 根据店铺名称或活动类型返回数据库中设计的固定数量
     */
    private int getOriginalQuotaForShop(Shop shop) {
        // 根据店铺名称或活动类型返回数据库中设计的固定数量
        String shopName = shop.getName();
        String activityType = shop.getActivityType();
        
        // 根据店铺名称判断（3、5、1的配置）
        if (shopName != null) {
            if (shopName.contains("外婆家") || shopName.contains("外婆")) {
                return 3; // 外婆家：3个名额
            } else if (shopName.contains("肯德基") || shopName.contains("KFC")) {
                return 5; // 肯德基：5个名额
            } else if (shopName.contains("麦当劳") || shopName.contains("McDonald")) {
                return 1; // 麦当劳：1个名额
            }
        }
        
        // 根据活动类型判断（备用逻辑）
        if ("takeout".equals(activityType)) {
            return 20; // 外卖活动原始名额
        } else if ("groupbuy".equals(activityType)) {
            return 15; // 团购活动原始名额
        } else {
            return 10; // 默认原始名额
        }
    }
} 