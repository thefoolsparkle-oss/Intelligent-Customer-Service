package cn.edu.zwu.shop.common.media;

import cn.edu.zwu.shop.common.properties.ShopProperties;
import org.springframework.stereotype.Component;

@Component
public class MediaUrlResolver {

    private final ShopProperties properties;

    public MediaUrlResolver(ShopProperties properties) {
        this.properties = properties;
    }

    public String toAbsolute(String relativePath) {
        return properties.getStaticUrl() + relativePath;
    }
}
