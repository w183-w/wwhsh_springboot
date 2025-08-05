package demo.repository;

import demo.model.Shop;
import demo.model.Merchant;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.List;

@Repository
public interface ShopRepository extends JpaRepository<Shop, Long> {
    List<Shop> findByMerchant(Merchant merchant);
    List<Shop> findByMerchantId(Long merchantId);
    Shop findByNameAndMerchant(String name, Merchant merchant);
    List<Shop> findByActivityTypeIn(List<String> activityTypes);
} 