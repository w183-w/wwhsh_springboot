package demo.service;

import demo.model.UserLocation;
import demo.repository.UserLocationRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Optional;

@Service
public class UserLocationService {
    
    @Autowired
    private UserLocationRepository userLocationRepository;
    
    /**
     * 保存用户位置
     */
    public UserLocation saveUserLocation(UserLocation userLocation) {
        String now = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss"));
        
        if (userLocation.getId() == null) {
            // 新增位置
            userLocation.setCreateTime(now);
            userLocation.setUpdateTime(now);
            
            // 如果設置為默認位置，先取消其他默認位置
            if (userLocation.getIsDefault() != null && userLocation.getIsDefault()) {
                clearDefaultLocation(userLocation.getUserId());
            }
        } else {
            // 更新位置
            userLocation.setUpdateTime(now);
            
            // 如果設置為默認位置，先取消其他默認位置
            if (userLocation.getIsDefault() != null && userLocation.getIsDefault()) {
                clearDefaultLocation(userLocation.getUserId());
            }
        }
        
        // name/phone 字段已在实体中，直接保存
        return userLocationRepository.save(userLocation);
    }
    
    /**
     * 根据用户ID获取所有位置
     */
    public List<UserLocation> getUserLocations(Long userId) {
        return userLocationRepository.findByUserId(userId);
    }
    
    /**
     * 根据用户ID获取默认位置
     */
    public Optional<UserLocation> getDefaultLocation(Long userId) {
        return userLocationRepository.findByUserIdAndIsDefaultTrue(userId);
    }
    
    /**
     * 根據ID獲取位置
     */
    public Optional<UserLocation> getLocationById(Long id) {
        return userLocationRepository.findById(id);
    }
    
    /**
     * 根据用户ID和地址获取位置
     */
    public Optional<UserLocation> getLocationByUserIdAndAddress(Long userId, String address) {
        return userLocationRepository.findByUserIdAndAddress(userId, address);
    }
    
    /**
     * 设置默认位置
     */
    public UserLocation setDefaultLocation(Long userId, Long locationId) {
        // 先取消所有默认位置
        clearDefaultLocation(userId);
        
        // 设置新的默认位置
        Optional<UserLocation> locationOpt = userLocationRepository.findById(locationId);
        if (locationOpt.isPresent()) {
            UserLocation location = locationOpt.get();
            location.setIsDefault(true);
            location.setUpdateTime(LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss")));
            return userLocationRepository.save(location);
        }
        
        return null;
    }
    
    /**
     * 删除位置
     */
    public void deleteLocation(Long locationId) {
        userLocationRepository.deleteById(locationId);
    }
    
    /**
     * 根据用户ID删除所有位置
     */
    public void deleteAllUserLocations(Long userId) {
        userLocationRepository.deleteByUserId(userId);
    }
    
    /**
     * 清除用户的默认位置
     */
    private void clearDefaultLocation(Long userId) {
        Optional<UserLocation> defaultLocation = userLocationRepository.findByUserIdAndIsDefaultTrue(userId);
        if (defaultLocation.isPresent()) {
            UserLocation location = defaultLocation.get();
            location.setIsDefault(false);
            location.setUpdateTime(LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss")));
            userLocationRepository.save(location);
        }
    }
    
    /**
     * 检查用户是否有默认位置
     */
    public boolean hasDefaultLocation(Long userId) {
        return userLocationRepository.existsByUserIdAndIsDefaultTrue(userId);
    }
} 