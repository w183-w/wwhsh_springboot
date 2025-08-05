package demo.service;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.JsonNode;
import java.util.HashMap;
import java.util.Map;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.net.HttpURLConnection;
import java.net.URL;

@Service
public class AmapLocationService {
    
    private static final Logger log = LoggerFactory.getLogger(AmapLocationService.class);
    
    @Value("${amap.api.key:your_amap_key_here}")
    private String amapApiKey;
    
    private final RestTemplate restTemplate;
    private final ObjectMapper objectMapper;
    
    public AmapLocationService(RestTemplate restTemplate) {
        this.restTemplate = restTemplate;
        this.objectMapper = new ObjectMapper();
    }
    
    /**
     * 逆地理编码 - 根据经纬度获取地址
     */
    public Map<String, Object> reverseGeocode(double latitude, double longitude) {
        try {
            System.out.println("=== 高德地图API调试信息 ===");
            System.out.println("API密钥: " + (amapApiKey != null ? amapApiKey.substring(0, 8) + "..." : "null"));
            System.out.println("纬度: " + latitude + ", 经度: " + longitude);
            
            // 检查API密钥是否配置
            if (amapApiKey == null || amapApiKey.trim().isEmpty() || "your_amap_key_here".equals(amapApiKey)) {
                System.out.println("❌ API密钥未正确配置");
                Map<String, Object> result = new HashMap<>();
                result.put("success", false);
                result.put("message", "高德地图API密钥未配置，请在application.properties中设置amap.api.key");
                return result;
            }
            
            System.out.println("✅ API密钥配置正确");
            
            // 构建API请求URL
            String url = String.format(
                "https://restapi.amap.com/v3/geocode/regeo?key=%s&location=%.6f,%.6f&output=json&extensions=all&batch=false&roadlevel=1",
                amapApiKey, longitude, latitude
            );
            
            System.out.println("调用高德地图API: " + url);
            
            // 添加请求超时设置
            org.springframework.http.HttpHeaders headers = new org.springframework.http.HttpHeaders();
            headers.set("User-Agent", "Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36");
            
            org.springframework.http.HttpEntity<String> entity = new org.springframework.http.HttpEntity<>(headers);
            
            // 使用 RestTemplate 的 exchange 方法以支持自定义请求头
            org.springframework.http.ResponseEntity<String> responseEntity = restTemplate.exchange(
                url, 
                org.springframework.http.HttpMethod.GET, 
                entity, 
                String.class
            );
            
            String response = responseEntity.getBody();
            System.out.println("API响应状态码: " + responseEntity.getStatusCode());
            System.out.println("API响应: " + response);
            
            if (response == null || response.trim().isEmpty()) {
                System.out.println("❌ API返回空响应");
                Map<String, Object> result = new HashMap<>();
                result.put("success", false);
                result.put("message", "API返回空响应，请检查网络连接和API密钥");
                return result;
            }
            
            JsonNode jsonNode = objectMapper.readTree(response);
            
            Map<String, Object> result = new HashMap<>();
            result.put("rawApiResponse", response); // 新增：原始响应
            
            if ("1".equals(jsonNode.get("status").asText())) {
                JsonNode regeocode = jsonNode.get("regeocode");
                JsonNode addressComponent = regeocode.get("addressComponent");
                
                String formattedAddress = regeocode.get("formatted_address").asText();
                String province = addressComponent.get("province").asText();
                String city = addressComponent.get("city").asText();
                String district = addressComponent.get("district").asText();
                String township = addressComponent.get("township").asText();
                
                System.out.println("✅ API解析成功: " + formattedAddress);
                
                result.put("success", true);
                result.put("address", formattedAddress);
                result.put("province", province);
                result.put("city", city);
                result.put("district", district);
                result.put("township", township);
                result.put("latitude", latitude);
                result.put("longitude", longitude);
            } else {
                String errorInfo = jsonNode.has("info") ? jsonNode.get("info").asText() : "未知错误";
                System.out.println("❌ API返回错误: " + errorInfo);
                result.put("success", false);
                result.put("message", "逆地理编码失败: " + errorInfo);
            }
            
            return result;
            
        } catch (Exception e) {
            System.out.println("❌ 逆地理编码异常: " + e.getMessage());
            e.printStackTrace();
            Map<String, Object> result = new HashMap<>();
            result.put("success", false);
            result.put("message", "逆地理编码异常: " + e.getMessage());
            return result;
        }
    }
    
    /**
     * 地理编码 - 根据地址获取经纬度
     */
    public Map<String, Object> geocode(String address) {
        int maxRetries = 3; // 减少重试次数，避免过度请求
        int retryDelay = 2000; // 增加延迟时间，避免并发限制
        
        // 地址预处理 - 简化地址格式
        String processedAddress = preprocessAddress(address);
        
        for (int attempt = 1; attempt <= maxRetries; attempt++) {
            try {
                log.info("地理编码尝试 {}/{}: {} -> {}", attempt, maxRetries, address, processedAddress);
                
                // 构建请求URL - 移除城市限制，支持浙江省内所有城市
                String url = String.format(
                    "https://restapi.amap.com/v3/geocode/geo?key=%s&address=%s&output=json&batch=false",
                    amapApiKey, 
                    java.net.URLEncoder.encode(processedAddress, "UTF-8")
                );
                
                // 发送HTTP请求
                URL apiUrl = new URL(url);
                HttpURLConnection connection = (HttpURLConnection) apiUrl.openConnection();
                connection.setRequestMethod("GET");
                connection.setConnectTimeout(10000);
                connection.setReadTimeout(15000);
                
                int responseCode = connection.getResponseCode();
                if (responseCode == 200) {
                    BufferedReader reader = new BufferedReader(
                        new InputStreamReader(connection.getInputStream(), "UTF-8")
                    );
                    StringBuilder response = new StringBuilder();
                    String line;
                    while ((line = reader.readLine()) != null) {
                        response.append(line);
                    }
                    reader.close();
                    
                    // 解析JSON响应
                    JsonNode jsonResponse = objectMapper.readTree(response.toString());
                    String status = jsonResponse.get("status").asText();
                    
                    if ("1".equals(status)) {
                        JsonNode geocodes = jsonResponse.get("geocodes");
                        if (geocodes.isArray() && geocodes.size() > 0) {
                            JsonNode geocode = geocodes.get(0);
                            String location = geocode.get("location").asText();
                            String[] coords = location.split(",");
                            
                            Map<String, Object> result = new HashMap<>();
                            result.put("success", true);
                            result.put("longitude", Double.parseDouble(coords[0]));
                            result.put("latitude", Double.parseDouble(coords[1]));
                            result.put("formatted_address", geocode.get("formatted_address").asText());
                            result.put("province", geocode.get("province").asText());
                            result.put("city", geocode.get("city").asText());
                            result.put("district", geocode.get("district").asText());
                            result.put("address", address);
                            
                            log.info("地理编码成功: {} -> {}, {}", address, coords[0], coords[1]);
                            return result;
                        }
                    } else {
                        String info = jsonResponse.has("info") ? jsonResponse.get("info").asText() : "未知错误";
                        log.warn("地理编码API返回错误: {}", info);
                        
                        // 如果是并发限制错误，等待后重试
                        if (info.contains("CUQPS_HAS_EXCEEDED_THE_LIMIT")) {
                            if (attempt < maxRetries) {
                                log.info("遇到并发限制，等待 {}ms 后重试...", retryDelay);
                                Thread.sleep(retryDelay);
                                retryDelay *= 2; // 指数退避
                                continue;
                            }
                        }
                        
                        // 如果是数据错误，尝试简化地址
                        if (info.contains("ENGINE_RESPONSE_DATA_ERROR") && attempt < maxRetries) {
                            log.info("数据错误，尝试简化地址...");
                            processedAddress = simplifyAddress(processedAddress);
                            continue;
                        }
                    }
                } else {
                    log.warn("HTTP请求失败，状态码: {}", responseCode);
                }
                
                connection.disconnect();
                
            } catch (Exception e) {
                log.error("地理编码异常 (尝试 {}/{}): {}", attempt, maxRetries, e.getMessage());
                
                if (attempt < maxRetries) {
                    try {
                        log.info("等待 {}ms 后重试...", retryDelay);
                        Thread.sleep(retryDelay);
                        retryDelay *= 2; // 指数退避
                    } catch (InterruptedException ie) {
                        Thread.currentThread().interrupt();
                        break;
                    }
                }
            }
        }
        
        // 所有重试都失败了
        Map<String, Object> result = new HashMap<>();
        result.put("success", false);
        result.put("message", "地理编码失败: 所有重试都失败了");
        log.error("地理编码失败: {}", address);
        return result;
    }
    
    /**
     * 预处理地址
     */
    private String preprocessAddress(String address) {
        if (address == null || address.trim().isEmpty()) {
            return "";
        }
        
        // 移除多余的标点符号和空格
        String processed = address.replaceAll("[\\s\\-\\_]+", " ").trim();
        
        // 处理衢州地址
        if (processed.contains("衢州") || processed.contains("开化")) {
            return "浙江省衢州市" + processed.replace("衢州", "").replace("开化", "开化县");
        }
        
        // 处理嘉兴地址
        if (processed.contains("嘉兴")) {
            return "浙江省嘉兴市" + processed.replace("嘉兴", "");
        }
        
        // 处理杭州地址
        if (processed.contains("杭州")) {
            return "浙江省杭州市" + processed.replace("杭州", "");
        }
        
        // 如果地址太短且不包含省份信息，添加浙江省
        if (processed.length() < 10 && !processed.contains("省")) {
            // 根据地址内容判断城市
            if (processed.contains("衢州") || processed.contains("开化")) {
                processed = "浙江省衢州市" + processed;
            } else if (processed.contains("嘉兴")) {
                processed = "浙江省嘉兴市" + processed;
            } else {
                processed = "浙江省杭州市" + processed;
            }
        }
        
        return processed;
    }
    
    /**
     * 简化地址
     */
    private String simplifyAddress(String address) {
        // 移除详细地址，只保留主要部分
        if (address.contains("地铁")) {
            return address.split("地铁")[0] + "地铁站";
        }
        if (address.contains("步行")) {
            return address.split("步行")[0];
        }
        if (address.contains("交叉口")) {
            return address.split("交叉口")[0] + "交叉口";
        }
        
        return address;
    }
    
    /**
     * 计算两点间距离
     */
    public double calculateDistance(double lat1, double lon1, double lat2, double lon2) {
        try {
            String url = String.format(
                "https://restapi.amap.com/v3/distance?key=%s&origins=%f,%f&destination=%f,%f&output=json",
                amapApiKey, lon1, lat1, lon2, lat2
            );
            
            String response = restTemplate.getForObject(url, String.class);
            JsonNode jsonNode = objectMapper.readTree(response);
            
            if ("1".equals(jsonNode.get("status").asText())) {
                JsonNode results = jsonNode.get("results");
                if (results.isArray() && results.size() > 0) {
                    JsonNode firstResult = results.get(0);
                    return firstResult.get("distance").asDouble() / 1000.0; // 转换为公里
                }
            }
            
            // 如果API调用失败，使用Haversine公式计算
            return calculateDistanceHaversine(lat1, lon1, lat2, lon2);
            
        } catch (Exception e) {
            // 使用Haversine公式作为备选方案
            return calculateDistanceHaversine(lat1, lon1, lat2, lon2);
        }
    }
    
    /**
     * 使用Haversine公式计算距离（备选方案）
     */
    private double calculateDistanceHaversine(double lat1, double lon1, double lat2, double lon2) {
        final int R = 6371; // 地球半径，单位公里
        
        double latDistance = Math.toRadians(lat2 - lat1);
        double lonDistance = Math.toRadians(lon2 - lon1);
        
        double a = Math.sin(latDistance / 2) * Math.sin(latDistance / 2)
                + Math.cos(Math.toRadians(lat1)) * Math.cos(Math.toRadians(lat2))
                * Math.sin(lonDistance / 2) * Math.sin(lonDistance / 2);
        
        double c = 2 * Math.atan2(Math.sqrt(a), Math.sqrt(1 - a));
        
        return R * c;
    }
    
    /**
     * 获取高德地图API密钥
     */
    public String getAmapApiKey() {
        return amapApiKey;
    }
    
    /**
     * 测试API密钥是否有效
     */
    public Map<String, Object> testApiKey() {
        try {
            System.out.println("=== 测试高德地图API密钥 ===");
            
            if (amapApiKey == null || amapApiKey.trim().isEmpty() || "your_amap_key_here".equals(amapApiKey)) {
                Map<String, Object> result = new HashMap<>();
                result.put("success", false);
                result.put("message", "API密钥未配置");
                return result;
            }
            
            // 使用北京天安门的坐标进行测试
            double testLatitude = 39.9042;
            double testLongitude = 116.4074;
            
            String url = String.format(
                "https://restapi.amap.com/v3/geocode/regeo?key=%s&location=%.6f,%.6f&output=json",
                amapApiKey, testLongitude, testLatitude
            );
            
            System.out.println("测试URL: " + url);
            
            org.springframework.http.HttpHeaders headers = new org.springframework.http.HttpHeaders();
            headers.set("User-Agent", "Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36");
            
            org.springframework.http.HttpEntity<String> entity = new org.springframework.http.HttpEntity<>(headers);
            
            org.springframework.http.ResponseEntity<String> responseEntity = restTemplate.exchange(
                url, 
                org.springframework.http.HttpMethod.GET, 
                entity, 
                String.class
            );
            
            String response = responseEntity.getBody();
            System.out.println("测试响应: " + response);
            
            JsonNode jsonNode = objectMapper.readTree(response);
            
            Map<String, Object> result = new HashMap<>();
            
            if ("1".equals(jsonNode.get("status").asText())) {
                result.put("success", true);
                result.put("message", "API密钥有效");
                result.put("testAddress", jsonNode.get("regeocode").get("formatted_address").asText());
            } else {
                String errorInfo = jsonNode.has("info") ? jsonNode.get("info").asText() : "未知错误";
                result.put("success", false);
                result.put("message", "API密钥无效: " + errorInfo);
            }
            
            return result;
            
        } catch (Exception e) {
            Map<String, Object> result = new HashMap<>();
            result.put("success", false);
            result.put("message", "API密钥测试失败: " + e.getMessage());
            return result;
        }
    }
} 