package demo.listener;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.context.event.ApplicationReadyEvent;
import org.springframework.context.ApplicationListener;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Component;

@Component
public class DatabaseConnectionListener implements ApplicationListener<ApplicationReadyEvent> {

    @Autowired
    private JdbcTemplate jdbcTemplate;

    @Override
    public void onApplicationEvent(ApplicationReadyEvent event) {
        try {
            jdbcTemplate.execute("SELECT 1");
            System.out.println("数据库连接成功！");
            
            // 初始化测试数据
            initializeTestData();
        } catch (Exception e) {
            System.err.println("数据库连接失败: " + e.getMessage());
        }
    }
    
    private void initializeTestData() {
        try {
            // 检查是否已存在测试数据
            Integer merchantCount = jdbcTemplate.queryForObject("SELECT COUNT(*) FROM merchant WHERE username = 'admin'", Integer.class);
            if (merchantCount == null || merchantCount == 0) {
                // 插入商家测试数据
                jdbcTemplate.execute("INSERT INTO merchant (username, password, shop_name, phone) VALUES ('admin', '123456', '测试商店', '13800138000')");
                System.out.println("商家测试数据初始化成功！");
            }
            
            // 检查用户测试数据
            Integer userCount = jdbcTemplate.queryForObject("SELECT COUNT(*) FROM user WHERE username = 'admin'", Integer.class);
            if (userCount == null || userCount == 0) {
                jdbcTemplate.execute("INSERT INTO user (username, password, phone) VALUES ('admin', '123456', '13800138000')");
                System.out.println("用户测试数据初始化成功！");
            }
            
            // 检查管理员测试数据
            Integer adminCount = jdbcTemplate.queryForObject("SELECT COUNT(*) FROM admin WHERE username = 'admin'", Integer.class);
            if (adminCount == null || adminCount == 0) {
                jdbcTemplate.execute("INSERT INTO admin (username, password) VALUES ('admin', '123456')");
                System.out.println("管理员测试数据初始化成功！");
            }
            
        } catch (Exception e) {
            System.err.println("初始化测试数据失败: " + e.getMessage());
        }
    }
} 