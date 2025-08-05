package demo.repository;

import demo.model.Merchant;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface MerchantRepository extends JpaRepository<Merchant, Long> {
    Merchant findByUsername(String username);
    Merchant findByUsernameAndPassword(String username, String password);
} 