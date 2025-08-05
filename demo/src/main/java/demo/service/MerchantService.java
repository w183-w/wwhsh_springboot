package demo.service;

import demo.model.Merchant;
import demo.repository.MerchantRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

@Service
public class MerchantService {
    @Autowired
    private MerchantRepository merchantRepository;
    
    public Merchant register(Merchant merchant) {
        // 检查用户名是否已存在
        Merchant existingMerchant = merchantRepository.findByUsername(merchant.getUsername());
        if (existingMerchant != null) {
            return null; // 用户名已存在
        }
        return merchantRepository.save(merchant);
    }
    
    public Merchant login(String username, String password) {
        Merchant merchant = merchantRepository.findByUsername(username);
        System.out.println("查到的商家: " + merchant);
        if (merchant != null) {
            System.out.println("数据库密码: [" + merchant.getPassword() + "], 输入密码: [" + password + "]");
            System.out.println("密码比较结果: " + merchant.getPassword().equals(password));
        }
        if (merchant != null && merchant.getPassword().equals(password)) {
            return merchant; // 登录成功
        }
        return null; // 登录失败
    }
    
    public Merchant getMerchantById(Long id) {
        return merchantRepository.findById(id).orElse(null);
    }
    
    public Merchant updateMerchant(Merchant merchant) {
        return merchantRepository.save(merchant);
    }
} 