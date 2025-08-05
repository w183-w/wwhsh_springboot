package demo.service;

import demo.model.Admin;
import demo.repository.AdminRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

@Service
public class AdminService {
    @Autowired
    private AdminRepository adminRepository;
    
    public Admin register(Admin admin) {
        // 检查用户名是否已存在
        Admin existingAdmin = adminRepository.findByUsername(admin.getUsername());
        if (existingAdmin != null) {
            return null; // 用户名已存在
        }
        return adminRepository.save(admin);
    }
    
    public Admin login(String username, String password) {
        Admin admin = adminRepository.findByUsername(username);
        System.out.println("查到的管理员: " + admin);
        if (admin != null) {
            System.out.println("数据库密码: [" + admin.getPassword() + "], 输入密码: [" + password + "]");
        }
        if (admin != null && admin.getPassword().equals(password)) {
            return admin; // 登录成功
        }
        return null; // 登录失败
    }
    
    public Admin getAdminById(Long id) {
        return adminRepository.findById(id).orElse(null);
    }
} 