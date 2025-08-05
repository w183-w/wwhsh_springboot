package demo.config;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.client.RestTemplate;
import org.springframework.web.servlet.config.annotation.ResourceHandlerRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;
import java.io.File;

@Configuration
public class WebConfig implements WebMvcConfigurer {
    
    @Override
    public void addResourceHandlers(ResourceHandlerRegistry registry) {
        // 配置静态资源访问（使用绝对路径）
        String currentDir = System.getProperty("user.dir");
        String uploadPath = "file:" + currentDir + File.separator + "uploads" + File.separator;
        
        // 添加demo目录下的uploads路径，因为FileUploadController将文件保存到demo/uploads目录
        String demoUploadPath = "file:" + currentDir + File.separator + "demo" + File.separator + "uploads" + File.separator;
        
        // 添加父目录的uploads路径，因为图片文件在springboot/uploads目录中
        String parentUploadPath = "file:" + currentDir + File.separator + ".." + File.separator + "uploads" + File.separator;
        
        registry.addResourceHandler("/uploads/**")
                .addResourceLocations(uploadPath, demoUploadPath, parentUploadPath)
                .setCachePeriod(0); // 禁用缓存，避免304问题
        
        System.out.println("静态资源路径配置: " + uploadPath);
        System.out.println("Demo目录静态资源路径配置: " + demoUploadPath);
        System.out.println("父目录静态资源路径配置: " + parentUploadPath);
    }

    @Bean
    public RestTemplate restTemplate() {
        return new RestTemplate();
    }
} 