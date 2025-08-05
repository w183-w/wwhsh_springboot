package demo.repository;

import demo.model.UserLocation;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.List;
import java.util.Optional;

@Repository
public interface UserLocationRepository extends JpaRepository<UserLocation, Long> {
    
    /**
     * 根据用户ID查找所有位置
     */
    List<UserLocation> findByUserId(Long userId);
    
    /**
     * 根据用户ID查找默认位置
     */
    Optional<UserLocation> findByUserIdAndIsDefaultTrue(Long userId);
    
    /**
     * 根据用户ID和地址查找位置
     */
    Optional<UserLocation> findByUserIdAndAddress(Long userId, String address);
    
    /**
     * 根据用户ID删除所有位置
     */
    void deleteByUserId(Long userId);
    
    /**
     * 检查用户是否有默认位置
     */
    boolean existsByUserIdAndIsDefaultTrue(Long userId);
} 