package demo.controller;

import demo.model.Shop;
import demo.model.Merchant;
import demo.service.ShopService;
import demo.service.MerchantService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.node.ObjectNode;
import com.fasterxml.jackson.databind.node.ArrayNode;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/shop")
public class ShopController {
    @Autowired
    private ShopService shopService;
    
    @Autowired
    private MerchantService merchantService;
    
    @Autowired
    private ObjectMapper objectMapper;
    
    // 添加店铺
    @PostMapping("/add")
    public ResponseEntity<?> addShop(@RequestBody Map<String, Object> shopData) {
        try {
            // 获取商家ID
            Long merchantId = Long.valueOf(shopData.get("merchantId").toString());
            Merchant merchant = merchantService.getMerchantById(merchantId);
            
            if (merchant == null) {
                return ResponseEntity.badRequest().body("{\"success\":false,\"message\":\"商家不存在\",\"data\":null}");
            }
            
            // 创建店铺对象
            Shop shop = new Shop();
            shop.setName((String) shopData.get("name"));
            shop.setDescription((String) shopData.get("description"));
            shop.setImageUrl((String) shopData.get("imageUrl"));
            shop.setPlatform((String) shopData.get("platform"));
            shop.setNeedFeedback((Boolean) shopData.get("needFeedback"));
            shop.setQuota((Integer) shopData.get("quota"));
            shop.setRebateRule((String) shopData.get("rebateRule"));
            shop.setAddress((String) shopData.get("address"));
            shop.setHighRebate((Boolean) shopData.get("highRebate"));
            shop.setBigBrand((Boolean) shopData.get("bigBrand"));
            shop.setTypes((String) shopData.get("types"));
            shop.setActivityType((String) shopData.get("activityType"));
            shop.setLatitude((Double) shopData.get("latitude"));
            shop.setLongitude((Double) shopData.get("longitude"));
            shop.setServiceType((String) shopData.get("serviceType"));
            shop.setMerchant(merchant);
            
            // 保存店铺
            Shop savedShop = shopService.addShop(shop);
            
            // 手动构造JSON响应
            ObjectNode response = objectMapper.createObjectNode();
            response.put("success", true);
            response.put("message", "店铺添加成功");
            ObjectNode data = objectMapper.createObjectNode();
            data.put("id", savedShop.getId());
            data.put("name", savedShop.getName());
            data.put("description", savedShop.getDescription());
            data.put("imageUrl", savedShop.getImageUrl());
            data.put("platform", savedShop.getPlatform());
            data.put("rebateRule", savedShop.getRebateRule());
            data.put("needFeedback", savedShop.getNeedFeedback());
            data.put("quota", savedShop.getQuota());
            data.put("address", savedShop.getAddress());
            data.put("highRebate", savedShop.getHighRebate());
            data.put("bigBrand", savedShop.getBigBrand());
            data.put("types", savedShop.getTypes());
            data.put("activityType", savedShop.getActivityType());
            data.put("latitude", savedShop.getLatitude());
            data.put("longitude", savedShop.getLongitude());
            data.put("serviceType", savedShop.getServiceType());
            data.put("merchantId", savedShop.getMerchant().getId());
            response.set("data", data);
            
            return ResponseEntity.ok(response.toString());
        } catch (Exception e) {
            return ResponseEntity.badRequest().body("{\"success\":false,\"message\":\"添加店铺失败: " + e.getMessage() + "\",\"data\":null}");
        }
    }
    
    // 获取商家的所有店铺
    @GetMapping("/merchant/{merchantId}")
    public ResponseEntity<?> getShopsByMerchant(@PathVariable Long merchantId) {
        try {
            List<Shop> shops = shopService.getShopsByMerchant(merchantId);
            
            // 手动构造JSON响应
            ObjectNode response = objectMapper.createObjectNode();
            response.put("success", true);
            response.put("message", "获取店铺列表成功");
            ArrayNode data = objectMapper.createArrayNode();
            
            for (Shop shop : shops) {
                ObjectNode shopNode = objectMapper.createObjectNode();
                shopNode.put("id", shop.getId());
                shopNode.put("name", shop.getName());
                shopNode.put("description", shop.getDescription());
                shopNode.put("imageUrl", shop.getImageUrl());
                shopNode.put("platform", shop.getPlatform());
                shopNode.put("rebateRule", shop.getRebateRule());
                shopNode.put("needFeedback", shop.getNeedFeedback());
                shopNode.put("quota", shop.getQuota());
                shopNode.put("address", shop.getAddress());
                shopNode.put("highRebate", shop.getHighRebate());
                shopNode.put("bigBrand", shop.getBigBrand());
                shopNode.put("types", shop.getTypes());
                shopNode.put("activityType", shop.getActivityType());
                shopNode.put("latitude", shop.getLatitude());
                shopNode.put("longitude", shop.getLongitude());
                shopNode.put("serviceType", shop.getServiceType());
                shopNode.put("merchantId", shop.getMerchant().getId());
                data.add(shopNode);
            }
            
            response.set("data", data);
            return ResponseEntity.ok(response.toString());
        } catch (Exception e) {
            return ResponseEntity.badRequest().body("{\"success\":false,\"message\":\"获取店铺列表失败: " + e.getMessage() + "\",\"data\":null}");
        }
    }
    
    // 根据ID获取店铺
    @GetMapping("/{shopId}")
    public ResponseEntity<?> getShopById(@PathVariable Long shopId) {
        try {
            Shop shop = shopService.getShopById(shopId);
            
            if (shop == null) {
                return ResponseEntity.badRequest().body("{\"success\":false,\"message\":\"店铺不存在\",\"data\":null}");
            }
            
            // 手动构造JSON响应
            ObjectNode response = objectMapper.createObjectNode();
            response.put("success", true);
            response.put("message", "获取店铺信息成功");
            ObjectNode data = objectMapper.createObjectNode();
            data.put("id", shop.getId());
            data.put("name", shop.getName());
            data.put("description", shop.getDescription());
            data.put("imageUrl", shop.getImageUrl());
            data.put("platform", shop.getPlatform());
            data.put("rebateRule", shop.getRebateRule());
            data.put("needFeedback", shop.getNeedFeedback());
            data.put("quota", shop.getQuota());
            data.put("address", shop.getAddress());
            data.put("highRebate", shop.getHighRebate());
            data.put("bigBrand", shop.getBigBrand());
            data.put("types", shop.getTypes());
            data.put("activityType", shop.getActivityType());
            data.put("latitude", shop.getLatitude());
            data.put("longitude", shop.getLongitude());
            data.put("serviceType", shop.getServiceType());
            data.put("merchantId", shop.getMerchant().getId());
            response.set("data", data);
            
            return ResponseEntity.ok(response.toString());
        } catch (Exception e) {
            return ResponseEntity.badRequest().body("{\"success\":false,\"message\":\"获取店铺信息失败: " + e.getMessage() + "\",\"data\":null}");
        }
    }
    
    // 更新店铺
    @PutMapping("/{shopId}")
    public ResponseEntity<?> updateShop(@PathVariable Long shopId, @RequestBody Map<String, Object> shopData) {
        try {
            Shop existingShop = shopService.getShopById(shopId);
            
            if (existingShop == null) {
                return ResponseEntity.badRequest().body("{\"success\":false,\"message\":\"店铺不存在\",\"data\":null}");
            }
            
            // 更新店铺信息
            existingShop.setName((String) shopData.get("name"));
            existingShop.setDescription((String) shopData.get("description"));
            existingShop.setImageUrl((String) shopData.get("imageUrl"));
            existingShop.setPlatform((String) shopData.get("platform"));
            existingShop.setNeedFeedback((Boolean) shopData.get("needFeedback"));
            existingShop.setQuota((Integer) shopData.get("quota"));
            existingShop.setRebateRule((String) shopData.get("rebateRule"));
            existingShop.setAddress((String) shopData.get("address"));
            existingShop.setHighRebate((Boolean) shopData.get("highRebate"));
            existingShop.setBigBrand((Boolean) shopData.get("bigBrand"));
            existingShop.setTypes((String) shopData.get("types"));
            existingShop.setActivityType((String) shopData.get("activityType"));
            existingShop.setLatitude((Double) shopData.get("latitude"));
            existingShop.setLongitude((Double) shopData.get("longitude"));
            existingShop.setServiceType((String) shopData.get("serviceType"));
            
            Shop updatedShop = shopService.updateShop(existingShop);
            
            // 手动构造JSON响应
            ObjectNode response = objectMapper.createObjectNode();
            response.put("success", true);
            response.put("message", "店铺更新成功");
            response.put("shouldRefresh", true); // 添加刷新标识
            ObjectNode data = objectMapper.createObjectNode();
            data.put("id", updatedShop.getId());
            data.put("name", updatedShop.getName());
            data.put("description", updatedShop.getDescription());
            data.put("imageUrl", updatedShop.getImageUrl());
            data.put("platform", updatedShop.getPlatform());
            data.put("rebateRule", updatedShop.getRebateRule());
            data.put("needFeedback", updatedShop.getNeedFeedback());
            data.put("quota", updatedShop.getQuota());
            data.put("address", updatedShop.getAddress());
            data.put("highRebate", updatedShop.getHighRebate());
            data.put("bigBrand", updatedShop.getBigBrand());
            data.put("types", updatedShop.getTypes());
            data.put("activityType", updatedShop.getActivityType());
            data.put("latitude", updatedShop.getLatitude());
            data.put("longitude", updatedShop.getLongitude());
            data.put("serviceType", updatedShop.getServiceType());
            data.put("merchantId", updatedShop.getMerchant().getId());
            response.set("data", data);
            
            return ResponseEntity.ok(response.toString());
        } catch (Exception e) {
            return ResponseEntity.badRequest().body("{\"success\":false,\"message\":\"更新店铺失败: " + e.getMessage() + "\",\"data\":null}");
        }
    }
    
    // 删除店铺
    @DeleteMapping("/{shopId}")
    public ResponseEntity<?> deleteShop(@PathVariable Long shopId) {
        try {
            Shop existingShop = shopService.getShopById(shopId);
            
            if (existingShop == null) {
                return ResponseEntity.badRequest().body("{\"success\":false,\"message\":\"店铺不存在\",\"data\":null}");
            }
            
            shopService.deleteShop(shopId);
            
            ObjectNode response = objectMapper.createObjectNode();
            response.put("success", true);
            response.put("message", "店铺删除成功");
            response.put("shouldRefresh", true); // 添加刷新标识
            response.set("data", objectMapper.nullNode());
            
            return ResponseEntity.ok(response.toString());
        } catch (Exception e) {
            return ResponseEntity.badRequest().body("{\"success\":false,\"message\":\"删除店铺失败: " + e.getMessage() + "\",\"data\":null}");
        }
    }

    // 查询所有店铺
    @GetMapping("/all")
    public ResponseEntity<?> getAllShops() {
        try {
            List<Shop> shops = shopService.getAllShops();
            ObjectNode response = objectMapper.createObjectNode();
            response.put("success", true);
            response.put("message", "获取所有店铺成功");
            ArrayNode data = objectMapper.createArrayNode();
            for (Shop shop : shops) {
                ObjectNode shopNode = objectMapper.createObjectNode();
                shopNode.put("id", shop.getId());
                shopNode.put("name", shop.getName());
                shopNode.put("description", shop.getDescription());
                shopNode.put("imageUrl", shop.getImageUrl());
                shopNode.put("platform", shop.getPlatform());
                shopNode.put("rebateRule", shop.getRebateRule());
                shopNode.put("needFeedback", shop.getNeedFeedback());
                shopNode.put("quota", shop.getQuota());
                shopNode.put("address", shop.getAddress());
                shopNode.put("highRebate", shop.getHighRebate());
                shopNode.put("bigBrand", shop.getBigBrand());
                shopNode.put("types", shop.getTypes());
                shopNode.put("activityType", shop.getActivityType());
                shopNode.put("latitude", shop.getLatitude());
                shopNode.put("longitude", shop.getLongitude());
                shopNode.put("serviceType", shop.getServiceType());
                shopNode.put("merchantId", shop.getMerchant().getId());
                data.add(shopNode);
            }
            response.set("data", data);
            return ResponseEntity.ok(response.toString());
        } catch (Exception e) {
            return ResponseEntity.badRequest().body("{\"success\":false,\"message\":\"获取所有店铺失败: " + e.getMessage() + "\",\"data\":null}");
        }
    }
} 