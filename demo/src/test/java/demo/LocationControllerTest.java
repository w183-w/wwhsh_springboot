package demo;

import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.TestPropertySource;

@SpringBootTest
@TestPropertySource(locations = "classpath:application-test.properties")
public class LocationControllerTest {
    
    @Test
    public void contextLoads() {
        // 测试Spring Boot应用是否能正常启动
    }
} 