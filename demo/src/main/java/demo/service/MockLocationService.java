package demo.service;

import org.springframework.stereotype.Service;
import java.util.HashMap;
import java.util.Map;

@Service
public class MockLocationService {
    
    /**
     * 模拟逆地理编码 - 根据经纬度获取地址
     */
    public Map<String, Object> reverseGeocode(double latitude, double longitude) {
        Map<String, Object> result = new HashMap<>();
        
        // 根据经纬度范围判断大致位置
        String address = getMockAddress(latitude, longitude);
        
        result.put("success", true);
        result.put("address", address);
        result.put("latitude", latitude);
        result.put("longitude", longitude);
        result.put("province", getProvince(latitude, longitude));
        result.put("city", getCity(latitude, longitude));
        result.put("district", getDistrict(latitude, longitude));
        
        return result;
    }
    
    /**
     * 模拟地理编码 - 根据地址获取经纬度
     */
    public Map<String, Object> geocode(String address) {
        Map<String, Object> result = new HashMap<>();
        
        // 根据地址关键词判断位置
        Map<String, Double> coordinates = getMockCoordinates(address);
        
        result.put("success", true);
        result.put("address", address);
        result.put("latitude", coordinates.get("latitude"));
        result.put("longitude", coordinates.get("longitude"));
        result.put("formatted_address", address);
        result.put("province", getProvince(coordinates.get("latitude"), coordinates.get("longitude")));
        result.put("city", getCity(coordinates.get("latitude"), coordinates.get("longitude")));
        result.put("district", getDistrict(coordinates.get("latitude"), coordinates.get("longitude")));
        
        return result;
    }
    
    /**
     * 计算两点间距离
     */
    public double calculateDistance(double lat1, double lon1, double lat2, double lon2) {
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
     * 根据经纬度获取模拟地址
     */
    private String getMockAddress(double latitude, double longitude) {
        // 更精确的经纬度范围判断
        if (latitude >= 39.8 && latitude <= 40.2 && longitude >= 116.2 && longitude <= 116.8) {
            return "北京市朝阳区望京SOHO";
        } else if (latitude >= 31.1 && latitude <= 31.4 && longitude >= 121.3 && longitude <= 121.6) {
            return "上海市静安区南京西路";
        } else if (latitude >= 22.4 && latitude <= 22.7 && longitude >= 113.9 && longitude <= 114.2) {
            return "深圳市南山区科技园";
        } else if (latitude >= 23.0 && latitude <= 23.3 && longitude >= 113.2 && longitude <= 113.5) {
            return "广州市天河区珠江新城";
        } else if (latitude >= 30.1 && latitude <= 30.4 && longitude >= 120.0 && longitude <= 120.3) {
            return "杭州市西湖区文三路";
        } else if (latitude >= 30.4 && latitude <= 30.7 && longitude >= 104.0 && longitude <= 104.3) {
            return "成都市锦江区春熙路";
        } else if (latitude >= 30.4 && latitude <= 30.7 && longitude >= 114.2 && longitude <= 114.5) {
            return "武汉市江汉区江汉路";
        } else if (latitude >= 34.2 && latitude <= 34.5 && longitude >= 108.8 && longitude <= 109.1) {
            return "西安市雁塔区大雁塔";
        } else if (latitude >= 32.0 && latitude <= 32.3 && longitude >= 118.7 && longitude <= 119.0) {
            return "南京市鼓楼区新街口";
        } else if (latitude >= 29.3 && latitude <= 29.6 && longitude >= 106.8 && longitude <= 107.1) {
            return "重庆市渝中区解放碑";
        } else {
            // 如果不在预设范围内，返回坐标信息
            return String.format("位置坐标: %.4f, %.4f", latitude, longitude);
        }
    }
    
    /**
     * 根据地址获取模拟坐标
     */
    private Map<String, Double> getMockCoordinates(String address) {
        Map<String, Double> coordinates = new HashMap<>();
        
        if (address.contains("北京")) {
            coordinates.put("latitude", 39.9042);
            coordinates.put("longitude", 116.4074);
        } else if (address.contains("上海")) {
            coordinates.put("latitude", 31.2304);
            coordinates.put("longitude", 121.4737);
        } else if (address.contains("深圳")) {
            coordinates.put("latitude", 22.5431);
            coordinates.put("longitude", 114.0579);
        } else if (address.contains("广州")) {
            coordinates.put("latitude", 23.1291);
            coordinates.put("longitude", 113.2644);
        } else if (address.contains("杭州")) {
            coordinates.put("latitude", 30.2741);
            coordinates.put("longitude", 120.1551);
        } else {
            // 默认返回深圳坐标
            coordinates.put("latitude", 22.5431);
            coordinates.put("longitude", 114.0579);
        }
        
        return coordinates;
    }
    
    /**
     * 获取省份
     */
    private String getProvince(double latitude, double longitude) {
        if (latitude >= 39.0 && latitude <= 41.0 && longitude >= 115.0 && longitude <= 117.0) {
            return "北京市";
        } else if (latitude >= 30.0 && latitude <= 32.0 && longitude >= 120.0 && longitude <= 122.0) {
            return "上海市";
        } else if (latitude >= 22.0 && latitude <= 24.0 && longitude >= 113.0 && longitude <= 115.0) {
            return "广东省";
        } else {
            return "未知省份";
        }
    }
    
    /**
     * 获取城市
     */
    private String getCity(double latitude, double longitude) {
        if (latitude >= 39.0 && latitude <= 41.0 && longitude >= 115.0 && longitude <= 117.0) {
            return "北京市";
        } else if (latitude >= 30.0 && latitude <= 32.0 && longitude >= 120.0 && longitude <= 122.0) {
            return "上海市";
        } else if (latitude >= 22.0 && latitude <= 24.0 && longitude >= 113.0 && longitude <= 115.0) {
            return "深圳市";
        } else {
            return "未知城市";
        }
    }
    
    /**
     * 获取区县
     */
    private String getDistrict(double latitude, double longitude) {
        if (latitude >= 39.0 && latitude <= 41.0 && longitude >= 115.0 && longitude <= 117.0) {
            return "朝阳区";
        } else if (latitude >= 30.0 && latitude <= 32.0 && longitude >= 120.0 && longitude <= 122.0) {
            return "静安区";
        } else if (latitude >= 22.0 && latitude <= 24.0 && longitude >= 113.0 && longitude <= 115.0) {
            return "南山区";
        } else {
            return "未知区县";
        }
    }
} 