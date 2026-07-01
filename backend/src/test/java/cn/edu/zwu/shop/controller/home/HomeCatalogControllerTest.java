package cn.edu.zwu.shop.controller.home;

import cn.edu.zwu.shop.support.AbstractMysqlIntegrationTest;
import org.junit.jupiter.api.Test;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

class HomeCatalogControllerTest extends AbstractMysqlIntegrationTest {

    @Test
    void categoryListShouldOnlyPrefixNonEmptyPicture() throws Exception {
        mockMvc.perform(get("/home/category"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.errno").value(0))
                .andExpect(jsonPath("$.data[0].picture").value(""));
    }

    @Test
    void goodsListShouldReturnDescOrderWithAbsoluteUrls() throws Exception {
        mockMvc.perform(get("/home/goods?category_id=7&pagesize=4&last_id=0"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.errno").value(0))
                .andExpect(jsonPath("$.data.length()").value(4))
                .andExpect(jsonPath("$.data[0].picture").value(org.hamcrest.Matchers.startsWith(shopProperties.getStaticUrl())));
    }

    @Test
    void goodsDetailMissingShouldReturnEmptyObject() throws Exception {
        mockMvc.perform(get("/home/goods/999999"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.errno").value(0))
                .andExpect(jsonPath("$.data").isMap());
    }

    @Test
    void goodsAlbumShouldReturnAlbumWithAbsoluteUrls() throws Exception {
        mockMvc.perform(get("/home/goods/album?goods_id=10"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.errno").value(0))
                .andExpect(jsonPath("$.data[0].picture").value(shopProperties.getStaticUrl() + "static/image/goods/album/apple1.jpg"));
    }

    @Test
    void goodsCartShouldReturnMatchingGoods() throws Exception {
        mockMvc.perform(get("/home/goods/cart?ids=10,7"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.errno").value(0))
                .andExpect(jsonPath("$.data.length()").value(2));
    }
}
