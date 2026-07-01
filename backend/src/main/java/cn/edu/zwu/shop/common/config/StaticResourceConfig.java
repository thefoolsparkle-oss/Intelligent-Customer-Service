package cn.edu.zwu.shop.common.config;

import cn.edu.zwu.shop.common.properties.ShopProperties;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.ResourceHandlerRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

@Configuration
public class StaticResourceConfig implements WebMvcConfigurer {

    private final ShopProperties properties;

    public StaticResourceConfig(ShopProperties properties) {
        this.properties = properties;
    }

    @Override
    public void addResourceHandlers(ResourceHandlerRegistry registry) {
        String storageLocation = "file:" + properties.getStorageRoot() + "/static/";
        registry.addResourceHandler("/static/**")
                .addResourceLocations(storageLocation, "classpath:/static/");
    }
}
