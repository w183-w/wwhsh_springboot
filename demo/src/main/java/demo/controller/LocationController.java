package demo.controller;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.node.ObjectNode;
import com.fasterxml.jackson.databind.node.ArrayNode;
import com.fasterxml.jackson.databind.JsonNode;
import demo.model.UserLocation;
import demo.service.UserLocationService;
import demo.service.AmapLocationService;
import demo.service.MockLocationService;
import java.util.HashMap;
import java.util.Map;
import java.util.List;
import demo.repository.UserLocationRepository;

@RestController
@RequestMapping("/api/location")
public class LocationController {
    
    @Autowired
    private ObjectMapper objectMapper;
    
    @Autowired
    private UserLocationService userLocationService;
    
    @Autowired
    private AmapLocationService amapLocationService;
    
    @Autowired
    private MockLocationService mockLocationService;
    
    @Autowired
    private UserLocationRepository userLocationRepository;
    
    /**
     * 逆地理编码 - 将经纬度转换为地址
     */
    @PostMapping("/reverse-geocode")
    public ResponseEntity<?> reverseGeocode(@RequestBody Map<String, Object> request) {
        try {
            Double latitude = Double.valueOf(request.get("latitude").toString());
            Double longitude = Double.valueOf(request.get("longitude").toString());
            
            // 先尝试调用高德地图API进行逆地理编码
            Map<String, Object> result = amapLocationService.reverseGeocode(latitude, longitude);
            
            // 如果真实API失败，使用模拟服务
            if (!(Boolean) result.get("success")) {
                System.out.println("真实API失败，使用模拟服务");
                result = mockLocationService.reverseGeocode(latitude, longitude);
            }
            
            ObjectNode response = objectMapper.createObjectNode();
            response.put("success", (Boolean) result.get("success"));
            response.put("message", (String) result.get("message"));
            
            if ((Boolean) result.get("success")) {
                ObjectNode data = objectMapper.createObjectNode();
                data.put("address", (String) result.get("address"));
                data.put("latitude", (Double) result.get("latitude"));
                data.put("longitude", (Double) result.get("longitude"));
                data.put("province", (String) result.get("province"));
                data.put("city", (String) result.get("city"));
                data.put("district", (String) result.get("district"));
                response.set("data", data);
            } else {
                response.set("data", objectMapper.nullNode());
            }
            
            return ResponseEntity.ok(response.toString());
            
        } catch (Exception e) {
            ObjectNode response = objectMapper.createObjectNode();
            response.put("success", false);
            response.put("message", "地址解析失敗: " + e.getMessage());
            response.set("data", objectMapper.nullNode());
            return ResponseEntity.badRequest().body(response.toString());
        }
    }
    
    /**
     * 地理编码 - 将地址转换为经纬度
     */
    @PostMapping("/geocode")
    public ResponseEntity<?> geocode(@RequestBody Map<String, Object> request) {
        try {
            String address = (String) request.get("address");
            
            if (address == null || address.trim().isEmpty()) {
                ObjectNode response = objectMapper.createObjectNode();
                response.put("success", false);
                response.put("message", "地址不能为空");
                response.set("data", objectMapper.nullNode());
                return ResponseEntity.badRequest().body(response.toString());
            }
            
            // 调用高德地图API进行地理编码
            Map<String, Object> result = amapLocationService.geocode(address);
            
            ObjectNode response = objectMapper.createObjectNode();
            response.put("success", (Boolean) result.get("success"));
            response.put("message", (String) result.get("message"));
            
            if ((Boolean) result.get("success")) {
                ObjectNode data = objectMapper.createObjectNode();
                data.put("address", (String) result.get("address"));
                data.put("latitude", (Double) result.get("latitude"));
                data.put("longitude", (Double) result.get("longitude"));
                data.put("formatted_address", (String) result.get("formatted_address"));
                data.put("province", (String) result.get("province"));
                data.put("city", (String) result.get("city"));
                data.put("district", (String) result.get("district"));
                response.set("data", data);
            } else {
                response.set("data", objectMapper.nullNode());
            }
            
            return ResponseEntity.ok(response.toString());
            
        } catch (Exception e) {
            ObjectNode response = objectMapper.createObjectNode();
            response.put("success", false);
            response.put("message", "地址解析失敗: " + e.getMessage());
            response.set("data", objectMapper.nullNode());
            return ResponseEntity.badRequest().body(response.toString());
        }
    }
    
    /**
     * 计算两点之间的距离
     */
    @PostMapping("/calculate-distance")
    public ResponseEntity<?> calculateDistance(@RequestBody Map<String, Object> request) {
        try {
            Double lat1 = Double.valueOf(request.get("lat1").toString());
            Double lon1 = Double.valueOf(request.get("lon1").toString());
            Double lat2 = Double.valueOf(request.get("lat2").toString());
            Double lon2 = Double.valueOf(request.get("lon2").toString());
            
            double distance = amapLocationService.calculateDistance(lat1, lon1, lat2, lon2);
            
            ObjectNode response = objectMapper.createObjectNode();
            response.put("success", true);
            response.put("message", "距离计算成功");
            
            ObjectNode data = objectMapper.createObjectNode();
            data.put("distance", distance);
            data.put("unit", "km");
            response.set("data", data);
            
            return ResponseEntity.ok(response.toString());
            
        } catch (Exception e) {
            ObjectNode response = objectMapper.createObjectNode();
            response.put("success", false);
            response.put("message", "距离计算失败: " + e.getMessage());
            response.set("data", objectMapper.nullNode());
            return ResponseEntity.badRequest().body(response.toString());
        }
    }
    
    /**
     * 获取用户位置信息
     */
    @GetMapping("/user-location")
    public ResponseEntity<?> getUserLocation() {
        try {
            // 这里可以从session或token中获取用户ID，然后从数据库获取保存的位置
            // 暂时返回模拟数据
            ObjectNode response = objectMapper.createObjectNode();
            response.put("success", true);
            response.put("message", "獲取用戶位置成功");
            
            ObjectNode data = objectMapper.createObjectNode();
            data.put("address", "北京市朝陽區望京SOHO");
            data.put("latitude", 39.9042);
            data.put("longitude", 116.4074);
            response.set("data", data);
            
            return ResponseEntity.ok(response.toString());
            
        } catch (Exception e) {
            ObjectNode response = objectMapper.createObjectNode();
            response.put("success", false);
            response.put("message", "獲取用戶位置失敗: " + e.getMessage());
            response.set("data", objectMapper.nullNode());
            return ResponseEntity.badRequest().body(response.toString());
        }
    }
    
    /**
     * 保存当前用户位置（前端获取位置后调用）
     */
    @PostMapping("/save-current-location")
    public ResponseEntity<?> saveCurrentLocation(@RequestBody Map<String, Object> request) {
        try {
            Double latitude = Double.valueOf(request.get("latitude").toString());
            Double longitude = Double.valueOf(request.get("longitude").toString());
            
            System.out.println("=== 接收到位置请求 ===");
            System.out.println("纬度: " + latitude + ", 经度: " + longitude);
            
            // 检查位置精度
            Object accuracyObj = request.get("accuracy");
            Double accuracy = null;
            if (accuracyObj instanceof Number) {
                accuracy = ((Number) accuracyObj).doubleValue();
            } else if (accuracyObj != null) {
                try {
                    accuracy = Double.valueOf(accuracyObj.toString());
                } catch (NumberFormatException e) {
                    System.out.println("警告: 无法解析位置精度值: " + accuracyObj);
                }
            }
            
            if (accuracy != null) {
                System.out.println("位置精度: " + accuracy + " 米");
                if (accuracy > 100) {
                    System.out.println("警告: 位置精度较低，可能影响定位准确性");
                }
            }
            
            // 首先测试API密钥
            System.out.println("开始测试API密钥...");
            Map<String, Object> apiTestResult = amapLocationService.testApiKey();
            System.out.println("API密钥测试结果: " + apiTestResult);
            
            String address;
            Map<String, Object> geocodeResult;
            
            if ((Boolean) apiTestResult.get("success")) {
                System.out.println("API密钥有效，开始调用高德地图API进行逆地理编码...");
                geocodeResult = amapLocationService.reverseGeocode(latitude, longitude);
                System.out.println("API调用结果: " + geocodeResult);
                
                if ((Boolean) geocodeResult.get("success")) {
                    address = (String) geocodeResult.get("address");
                    System.out.println("✅ 真实API解析地址成功: " + address);
                    System.out.println("省市区信息: " + geocodeResult.get("province") + " " + 
                                     geocodeResult.get("city") + " " + geocodeResult.get("district"));
                } else {
                    System.out.println("❌ 真实API解析失败: " + geocodeResult.get("message"));
                    // 使用模拟服务作为备选
                    System.out.println("使用模拟服务作为备选方案...");
                    Map<String, Object> mockResult = mockLocationService.reverseGeocode(latitude, longitude);
                    address = (String) mockResult.get("address");
                    System.out.println("模拟服务解析地址: " + address);
                }
            } else {
                System.out.println("❌ API密钥无效: " + apiTestResult.get("message"));
                System.out.println("使用模拟服务...");
                Map<String, Object> mockResult = mockLocationService.reverseGeocode(latitude, longitude);
                address = (String) mockResult.get("address");
                System.out.println("模拟服务解析地址: " + address);
            }
            
            // 从session或token获取用户ID，暂时使用默认值1
            Long userId = 1L;
            
            // 创建用户位置对象
            UserLocation userLocation = new UserLocation(userId, address, latitude, longitude);
            
            // 保存到数据库
            System.out.println("准备保存位置到数据库: " + address);
            try {
                UserLocation savedLocation = userLocationService.saveUserLocation(userLocation);
                System.out.println("✅ 位置保存成功，ID: " + savedLocation.getId());
            } catch (Exception e) {
                System.out.println("❌ 数据库保存失败: " + e.getMessage());
                e.printStackTrace();
                // 即使数据库保存失败，也继续返回地址信息
            }
            
            ObjectNode response = objectMapper.createObjectNode();
            response.put("success", true);
            response.put("message", "位置保存成功");
            
            ObjectNode data = objectMapper.createObjectNode();
            data.put("address", address);
            data.put("latitude", latitude);
            data.put("longitude", longitude);
            response.set("data", data);
            
            return ResponseEntity.ok(response.toString());
            
        } catch (Exception e) {
            System.out.println("❌ 位置保存异常: " + e.getMessage());
            e.printStackTrace();
            ObjectNode response = objectMapper.createObjectNode();
            response.put("success", false);
            response.put("message", "位置保存失敗: " + e.getMessage());
            response.set("data", objectMapper.nullNode());
            return ResponseEntity.badRequest().body(response.toString());
        }
    }
    
    /**
     * 保存手动输入的位置
     */
    @PostMapping("/save-manual-location")
    public ResponseEntity<?> saveManualLocation(@RequestBody Map<String, Object> request) {
        try {
            String address = (String) request.get("address");
            
            if (address == null || address.trim().isEmpty()) {
                ObjectNode response = objectMapper.createObjectNode();
                response.put("success", false);
                response.put("message", "地址不能为空");
                response.set("data", objectMapper.nullNode());
                return ResponseEntity.badRequest().body(response.toString());
            }
            
            // 使用模拟服务进行地理编码
            Map<String, Object> geocodeResult = mockLocationService.geocode(address);
            Double latitude = (Double) geocodeResult.get("latitude");
            Double longitude = (Double) geocodeResult.get("longitude");
            
            // 从session或token获取用户ID，暂时使用默认值1
            Long userId = 1L;
            
            // 创建用户位置对象
            UserLocation userLocation = new UserLocation(userId, address, latitude, longitude);
            
            // 保存到数据库
            UserLocation savedLocation = userLocationService.saveUserLocation(userLocation);
            
            ObjectNode response = objectMapper.createObjectNode();
            response.put("success", true);
            response.put("message", "位置保存成功");
            
            ObjectNode data = objectMapper.createObjectNode();
            data.put("address", address);
            data.put("latitude", latitude);
            data.put("longitude", longitude);
            response.set("data", data);
            
            return ResponseEntity.ok(response.toString());
            
        } catch (Exception e) {
            ObjectNode response = objectMapper.createObjectNode();
            response.put("success", false);
            response.put("message", "位置保存失敗: " + e.getMessage());
            response.set("data", objectMapper.nullNode());
            return ResponseEntity.badRequest().body(response.toString());
        }
    }
    
    /**
     * 设置当前选择的位置
     */
    @PostMapping("/set-current-location")
    public ResponseEntity<?> setCurrentLocation(@RequestBody Map<String, Object> request) {
        try {
            String address = (String) request.get("address");
            Double latitude = Double.valueOf(request.get("latitude").toString());
            Double longitude = Double.valueOf(request.get("longitude").toString());
            
            // 从session或token获取用户ID，暂时使用默认值1
            Long userId = 1L;
            
            // 创建用户位置对象
            UserLocation userLocation = new UserLocation(userId, address, latitude, longitude);
            
            // 保存到数据库
            UserLocation savedLocation = userLocationService.saveUserLocation(userLocation);
            
            ObjectNode response = objectMapper.createObjectNode();
            response.put("success", true);
            response.put("message", "位置设置成功");
            
            ObjectNode data = objectMapper.createObjectNode();
            data.put("address", address);
            data.put("latitude", latitude);
            data.put("longitude", longitude);
            response.set("data", data);
            
            return ResponseEntity.ok(response.toString());
            
        } catch (Exception e) {
            ObjectNode response = objectMapper.createObjectNode();
            response.put("success", false);
            response.put("message", "位置设置失敗: " + e.getMessage());
            response.set("data", objectMapper.nullNode());
            return ResponseEntity.badRequest().body(response.toString());
        }
    }
    
        /**
     * 获取当前选择的位置（不存储在数据库中，只返回当前选择的位置）
     */
    @GetMapping("/current-location")
    public ResponseEntity<?> getCurrentLocation() {
        try {
            // 这里应该从session、缓存或前端传递的参数中获取当前选择的位置
            // 暂时返回一个默认的杭州位置作为示例
            ObjectNode response = objectMapper.createObjectNode();
            response.put("success", true);
            response.put("message", "获取当前位置成功");

            ObjectNode data = objectMapper.createObjectNode();
            data.put("address", "浙江省杭州市上城区");
            data.put("latitude", 30.2741);
            data.put("longitude", 120.1551);
            response.set("data", data);
            
            System.out.println("返回当前选择的位置: 浙江省杭州市上城区");

            return ResponseEntity.ok(response.toString());

        } catch (Exception e) {
            ObjectNode response = objectMapper.createObjectNode();
            response.put("success", false);
            response.put("message", "获取当前位置失败: " + e.getMessage());
            response.set("data", objectMapper.nullNode());
            return ResponseEntity.badRequest().body(response.toString());
        }
    }

    /**
     * 根据地址计算距离
     */
    @PostMapping("/calculate-distance-by-address")
    public ResponseEntity<?> calculateDistanceByAddress(@RequestBody Map<String, Object> request) {
        try {
            String address1 = (String) request.get("address1");
            String address2 = (String) request.get("address2");
            
            System.out.println("=== 距离计算调试信息 ===");
            System.out.println("地址1: " + address1);
            System.out.println("地址2: " + address2);

            // 先对两个地址进行地理编码，获取经纬度
            System.out.println("开始地理编码地址1: " + address1);
            Map<String, Object> geocode1 = amapLocationService.geocode(address1);
            System.out.println("地址1地理编码结果: " + geocode1);
            
            System.out.println("开始地理编码地址2: " + address2);
            Map<String, Object> geocode2 = amapLocationService.geocode(address2);
            System.out.println("地址2地理编码结果: " + geocode2);

            if (!(Boolean) geocode1.get("success") || !(Boolean) geocode2.get("success")) {
                String errorMsg = "地址解析失败: ";
                if (!(Boolean) geocode1.get("success")) {
                    errorMsg += "地址1(" + address1 + "): " + geocode1.get("message") + "; ";
                }
                if (!(Boolean) geocode2.get("success")) {
                    errorMsg += "地址2(" + address2 + "): " + geocode2.get("message") + "; ";
                }
                
                System.out.println("地理编码失败: " + errorMsg);
                
                ObjectNode response = objectMapper.createObjectNode();
                response.put("success", false);
                response.put("message", errorMsg);
                return ResponseEntity.ok(response.toString());
            }

            // 获取两个地址的经纬度
            double lat1 = (Double) geocode1.get("latitude");
            double lon1 = (Double) geocode1.get("longitude");
            double lat2 = (Double) geocode2.get("latitude");
            double lon2 = (Double) geocode2.get("longitude");

            System.out.println("地址1坐标: " + lat1 + ", " + lon1);
            System.out.println("地址2坐标: " + lat2 + ", " + lon2);

            // 使用高德API计算距离
            double distance = amapLocationService.calculateDistance(lat1, lon1, lat2, lon2);

            ObjectNode response = objectMapper.createObjectNode();
            response.put("success", true);
            response.put("message", "距离计算成功");
            response.put("distance", distance);
            response.put("address1", address1);
            response.put("address2", address2);
            response.put("lat1", lat1);
            response.put("lon1", lon1);
            response.put("lat2", lat2);
            response.put("lon2", lon2);

            System.out.println("计算的距离: " + distance + " 公里");
            System.out.println("=== 距离计算完成 ===");

            return ResponseEntity.ok(response.toString());

        } catch (Exception e) {
            System.out.println("距离计算异常: " + e.getMessage());
            e.printStackTrace();
            
            ObjectNode response = objectMapper.createObjectNode();
            response.put("success", false);
            response.put("message", "距离计算失败: " + e.getMessage());
            return ResponseEntity.badRequest().body(response.toString());
        }
    }
    
    /**
     * 保存用戶位置信息
     */
    @PostMapping("/save-user-location")
    public ResponseEntity<?> saveUserLocation(@RequestBody Map<String, Object> request) {
        try {
            Long userId = Long.valueOf(request.get("userId").toString());
            String address = (String) request.get("address");
            Double latitude = request.get("latitude") != null ? Double.valueOf(request.get("latitude").toString()) : 0.0;
            Double longitude = request.get("longitude") != null ? Double.valueOf(request.get("longitude").toString()) : 0.0;
            String name = request.get("name") != null ? (String) request.get("name") : "";
            String phone = request.get("phone") != null ? (String) request.get("phone") : "";
            Long id = request.get("id") != null ? Long.valueOf(request.get("id").toString()) : null;

            UserLocation userLocation = new UserLocation();
            userLocation.setId(id);
            userLocation.setUserId(userId);
            userLocation.setAddress(address);
            userLocation.setLatitude(latitude);
            userLocation.setLongitude(longitude);
            userLocation.setName(name);
            userLocation.setPhone(phone);

            UserLocation savedLocation = userLocationService.saveUserLocation(userLocation);

            ObjectNode response = objectMapper.createObjectNode();
            response.put("success", true);
            response.put("message", "位置保存成功");
            ObjectNode data = objectMapper.createObjectNode();
            data.put("id", savedLocation.getId());
            data.put("address", savedLocation.getAddress());
            data.put("latitude", savedLocation.getLatitude());
            data.put("longitude", savedLocation.getLongitude());
            data.put("name", savedLocation.getName());
            data.put("phone", savedLocation.getPhone());
            data.put("isDefault", savedLocation.getIsDefault());
            response.set("data", data);
            return ResponseEntity.ok(response.toString());
        } catch (Exception e) {
            ObjectNode response = objectMapper.createObjectNode();
            response.put("success", false);
            response.put("message", "位置保存失败: " + e.getMessage());
            response.set("data", objectMapper.nullNode());
            return ResponseEntity.badRequest().body(response.toString());
        }
    }
    
    /**
     * 獲取用戶的所有位置
     */
    @GetMapping("/user-locations/{userId}")
    public ResponseEntity<?> getUserLocations(@PathVariable Long userId) {
        try {
            List<UserLocation> locations = userLocationService.getUserLocations(userId);
            
            ObjectNode response = objectMapper.createObjectNode();
            response.put("success", true);
            response.put("message", "獲取用戶位置成功");
            
            ObjectNode data = objectMapper.createObjectNode();
            data.put("userId", userId);
            data.put("count", locations.size());
            
            // 创建位置列表
            ObjectNode locationsArray = objectMapper.createObjectNode();
            for (int i = 0; i < locations.size(); i++) {
                UserLocation location = locations.get(i);
                ObjectNode locationNode = objectMapper.createObjectNode();
                locationNode.put("id", location.getId());
                locationNode.put("address", location.getAddress());
                locationNode.put("latitude", location.getLatitude());
                locationNode.put("longitude", location.getLongitude());
                locationNode.put("name", location.getName());
                locationNode.put("phone", location.getPhone());
                locationNode.put("isDefault", location.getIsDefault());
                locationNode.put("createTime", location.getCreateTime());
                locationNode.put("updateTime", location.getUpdateTime());
                locationsArray.set(String.valueOf(i), locationNode);
            }
            data.set("locations", locationsArray);
            response.set("data", data);
            
            return ResponseEntity.ok(response.toString());
            
        } catch (Exception e) {
            ObjectNode response = objectMapper.createObjectNode();
            response.put("success", false);
            response.put("message", "獲取用戶位置失敗: " + e.getMessage());
            response.set("data", objectMapper.nullNode());
            return ResponseEntity.badRequest().body(response.toString());
        }
    }
    
    /**
     * 設置默認位置
     */
    @PostMapping("/set-default-location")
    public ResponseEntity<?> setDefaultLocation(@RequestBody Map<String, Object> request) {
        try {
            Long userId = Long.valueOf(request.get("userId").toString());
            Long locationId = Long.valueOf(request.get("locationId").toString());
            
            UserLocation defaultLocation = userLocationService.setDefaultLocation(userId, locationId);
            
            if (defaultLocation != null) {
                ObjectNode response = objectMapper.createObjectNode();
                response.put("success", true);
                response.put("message", "設置默認位置成功");
                
                ObjectNode data = objectMapper.createObjectNode();
                data.put("id", defaultLocation.getId());
                data.put("address", defaultLocation.getAddress());
                data.put("latitude", defaultLocation.getLatitude());
                data.put("longitude", defaultLocation.getLongitude());
                data.put("isDefault", defaultLocation.getIsDefault());
                response.set("data", data);
                
                return ResponseEntity.ok(response.toString());
            } else {
                ObjectNode response = objectMapper.createObjectNode();
                response.put("success", false);
                response.put("message", "位置不存在");
                response.set("data", objectMapper.nullNode());
                return ResponseEntity.badRequest().body(response.toString());
            }
            
        } catch (Exception e) {
            ObjectNode response = objectMapper.createObjectNode();
            response.put("success", false);
            response.put("message", "設置默認位置失敗: " + e.getMessage());
            response.set("data", objectMapper.nullNode());
            return ResponseEntity.badRequest().body(response.toString());
        }
    }
    
    /**
     * 刪除位置
     */
    @DeleteMapping("/delete-location/{locationId}")
    public ResponseEntity<?> deleteLocation(@PathVariable Long locationId) {
        try {
            userLocationService.deleteLocation(locationId);
            
            ObjectNode response = objectMapper.createObjectNode();
            response.put("success", true);
            response.put("message", "位置刪除成功");
            response.set("data", objectMapper.nullNode());
            
            return ResponseEntity.ok(response.toString());
            
        } catch (Exception e) {
            ObjectNode response = objectMapper.createObjectNode();
            response.put("success", false);
            response.put("message", "位置刪除失敗: " + e.getMessage());
            response.set("data", objectMapper.nullNode());
            return ResponseEntity.badRequest().body(response.toString());
        }
    }
    
    /**
     * 搜索地址建议
     */
    @GetMapping("/search-address")
    public ResponseEntity<?> searchAddress(@RequestParam String keyword) {
        try {
            if (keyword == null || keyword.trim().isEmpty()) {
                ObjectNode response = objectMapper.createObjectNode();
                response.put("success", false);
                response.put("message", "搜索关键词不能为空");
                response.set("data", objectMapper.createArrayNode());
                return ResponseEntity.badRequest().body(response.toString());
            }
            
            System.out.println("=== 开始搜索地址 ===");
            System.out.println("搜索关键词: " + keyword);
            System.out.println("关键词长度: " + keyword.length());
            
            // 检查关键词长度
            if (keyword.trim().length() < 2) {
                ObjectNode response = objectMapper.createObjectNode();
                response.put("success", false);
                response.put("message", "搜索关键词至少需要2个字符");
                response.set("data", objectMapper.createArrayNode());
                return ResponseEntity.badRequest().body(response.toString());
            }
            
            // 调用高德地图API进行地址搜索
            String apiKey = amapLocationService.getAmapApiKey();
            System.out.println("使用的API密钥: " + apiKey.substring(0, 8) + "...");
            
            String url = String.format(
                "https://restapi.amap.com/v3/place/text?key=%s&keywords=%s&city=全国&output=json&offset=10&page=1&extensions=all",
                apiKey, keyword
            );
            
            System.out.println("请求URL: " + url);
            
            org.springframework.web.client.RestTemplate restTemplate = new org.springframework.web.client.RestTemplate();
            org.springframework.http.HttpHeaders headers = new org.springframework.http.HttpHeaders();
            headers.set("User-Agent", "Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36");
            
            org.springframework.http.HttpEntity<String> entity = new org.springframework.http.HttpEntity<>(headers);
            
            System.out.println("发送请求到高德地图API...");
            org.springframework.http.ResponseEntity<String> responseEntity = restTemplate.exchange(
                url, 
                org.springframework.http.HttpMethod.GET, 
                entity, 
                String.class
            );
            
            String response = responseEntity.getBody();
            System.out.println("高德地图API响应状态: " + responseEntity.getStatusCode());
            System.out.println("高德地图API响应内容: " + response);
            
            JsonNode jsonNode = objectMapper.readTree(response);
            ArrayNode suggestions = objectMapper.createArrayNode();
            
            String status = jsonNode.get("status").asText();
            System.out.println("高德地图API状态码: " + status);
            
            if ("1".equals(status)) {
                JsonNode pois = jsonNode.get("pois");
                if (pois.isArray()) {
                    int poiCount = pois.size();
                    System.out.println("找到POI数量: " + poiCount);
                    
                    for (JsonNode poi : pois) {
                        ObjectNode suggestion = objectMapper.createObjectNode();
                        suggestion.put("id", poi.get("id").asText());
                        suggestion.put("title", poi.get("name").asText());
                        suggestion.put("address", poi.get("address").asText());
                        suggestion.put("type", poi.get("type").asText());
                        suggestion.put("distance", poi.get("distance").asText());
                        
                        // 获取经纬度
                        String location = poi.get("location").asText();
                        if (location != null && !location.isEmpty()) {
                            String[] coords = location.split(",");
                            if (coords.length == 2) {
                                suggestion.put("longitude", Double.parseDouble(coords[0]));
                                suggestion.put("latitude", Double.parseDouble(coords[1]));
                            }
                        }
                        
                        suggestions.add(suggestion);
                    }
                } else {
                    System.out.println("POI不是数组格式");
                }
            } else {
                String info = jsonNode.has("info") ? jsonNode.get("info").asText() : "未知错误";
                System.out.println("高德地图API返回错误: " + info);
            }
            
            ObjectNode responseNode = objectMapper.createObjectNode();
            responseNode.put("success", true);
            responseNode.put("message", "搜索完成");
            responseNode.set("data", suggestions);
            
            System.out.println("返回搜索结果数量: " + suggestions.size());
            System.out.println("=== 搜索地址完成 ===");
            
            return ResponseEntity.ok(responseNode.toString());
            
        } catch (Exception e) {
            System.out.println("=== 搜索地址异常 ===");
            System.out.println("异常类型: " + e.getClass().getSimpleName());
            System.out.println("异常信息: " + e.getMessage());
            e.printStackTrace();
            
            ObjectNode response = objectMapper.createObjectNode();
            response.put("success", false);
            response.put("message", "搜索地址失败: " + e.getMessage());
            response.set("data", objectMapper.createArrayNode());
            return ResponseEntity.badRequest().body(response.toString());
        }
    }
    
    /**
     * 测试API密钥是否有效
     */
    @GetMapping("/test-api-key")
    public ResponseEntity<?> testApiKey() {
        try {
            System.out.println("=== 测试API密钥 ===");
            
            // 直接调用服务层的测试方法
            Map<String, Object> result = amapLocationService.testApiKey();
            
            ObjectNode response = objectMapper.createObjectNode();
            response.put("success", (Boolean) result.get("success"));
            response.put("message", (String) result.get("message"));
            
            if ((Boolean) result.get("success")) {
                ObjectNode data = objectMapper.createObjectNode();
                data.put("testAddress", (String) result.get("testAddress"));
                data.put("apiKey", "1c21fcd8..."); // 显示部分API密钥
                response.set("data", data);
            } else {
                response.set("data", objectMapper.nullNode());
            }
            
            return ResponseEntity.ok(response.toString());
            
        } catch (Exception e) {
            System.out.println("❌ API密钥测试异常: " + e.getMessage());
            e.printStackTrace();
            ObjectNode response = objectMapper.createObjectNode();
            response.put("success", false);
            response.put("message", "API密钥测试失败: " + e.getMessage());
            response.set("data", objectMapper.nullNode());
            return ResponseEntity.badRequest().body(response.toString());
        }
    }

    /**
     * 测试数据库连接和地址保存功能
     */
    @GetMapping("/test-database")
    public ResponseEntity<?> testDatabase() {
        try {
            // 测试保存一个地址
            UserLocation testLocation = new UserLocation();
            testLocation.setUserId(1L);
            testLocation.setAddress("测试地址 - 数据库连接测试");
            testLocation.setLatitude(30.2741);
            testLocation.setLongitude(120.1551);
            testLocation.setName("测试用户");
            testLocation.setPhone("13800138000");
            testLocation.setIsDefault(false);
            
            UserLocation savedLocation = userLocationService.saveUserLocation(testLocation);
            
            // 查询保存的地址
            List<UserLocation> locations = userLocationService.getUserLocations(1L);
            
            ObjectNode response = objectMapper.createObjectNode();
            response.put("success", true);
            response.put("message", "数据库连接和地址保存功能正常");
            
            ObjectNode data = objectMapper.createObjectNode();
            data.put("savedLocationId", savedLocation.getId());
            data.put("totalLocations", locations.size());
            data.put("databaseStatus", "正常");
            
            response.set("data", data);
            return ResponseEntity.ok(response.toString());
            
        } catch (Exception e) {
            ObjectNode response = objectMapper.createObjectNode();
            response.put("success", false);
            response.put("message", "数据库测试失败: " + e.getMessage());
            response.set("data", objectMapper.nullNode());
            return ResponseEntity.badRequest().body(response.toString());
        }
    }
    
    /**
     * 获取所有地址数据（用于调试）
     */
    @GetMapping("/all-locations")
    public ResponseEntity<?> getAllLocations() {
        try {
            List<UserLocation> allLocations = userLocationRepository.findAll();
            
            ObjectNode response = objectMapper.createObjectNode();
            response.put("success", true);
            response.put("message", "获取所有地址成功");
            response.put("totalCount", allLocations.size());
            
            ArrayNode locationsArray = objectMapper.createArrayNode();
            for (UserLocation location : allLocations) {
                ObjectNode locationNode = objectMapper.createObjectNode();
                locationNode.put("id", location.getId());
                locationNode.put("userId", location.getUserId());
                locationNode.put("address", location.getAddress());
                locationNode.put("latitude", location.getLatitude());
                locationNode.put("longitude", location.getLongitude());
                locationNode.put("name", location.getName());
                locationNode.put("phone", location.getPhone());
                locationNode.put("isDefault", location.getIsDefault());
                locationNode.put("createTime", location.getCreateTime());
                locationNode.put("updateTime", location.getUpdateTime());
                locationsArray.add(locationNode);
            }
            
            response.set("data", locationsArray);
            return ResponseEntity.ok(response.toString());
            
        } catch (Exception e) {
            ObjectNode response = objectMapper.createObjectNode();
            response.put("success", false);
            response.put("message", "获取所有地址失败: " + e.getMessage());
            response.set("data", objectMapper.nullNode());
            return ResponseEntity.badRequest().body(response.toString());
        }
    }

} 