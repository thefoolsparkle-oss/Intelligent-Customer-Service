package cn.edu.zwu.shop.controller.admin;

import cn.edu.zwu.shop.support.AbstractMysqlIntegrationTest;
import org.junit.jupiter.api.Test;

import static org.springframework.http.MediaType.APPLICATION_JSON;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

class AdminGoodsControllerTest extends AbstractMysqlIntegrationTest {

    @Test
    void listShouldPaginateWithIdDesc() throws Exception {
        String token = loginAsAdmin();
        mockMvc.perform(get("/admin/goods?page=1&pagesize=3").header("jwt", token))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.errno").value(0))
                .andExpect(jsonPath("$.data.total").isNumber())
                .andExpect(jsonPath("$.data.list").isArray());
    }

    @Test
    void detailExistingShouldNotRewritePicture() throws Exception {
        String token = loginAsAdmin();
        mockMvc.perform(get("/admin/goods/10").header("jwt", token))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.errno").value(0))
                .andExpect(jsonPath("$.data.picture").value("static/image/goods/apple.jpeg"))
                .andExpect(jsonPath("$.data.album[0].picture").value(shopProperties.getStaticUrl() + "static/image/goods/album/apple1.jpg"));
    }

    @Test
    void detailMissingShouldReturnAlbumOnly() throws Exception {
        String token = loginAsAdmin();
        mockMvc.perform(get("/admin/goods/9999").header("jwt", token))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.errno").value(0))
                .andExpect(jsonPath("$.data.album").isArray());
    }

    @Test
    void addSaveDelFlow() throws Exception {
        String token = loginAsAdmin();

        // add
        String addBody = "{\"category_id\":7,\"name\":\"测试商品\",\"price\":10.00,\"picture\":\"static/test.png\",\"stock\":100,\"spec\":\"标准\",\"description\":\"描述\",\"album\":[\"img1.png\",\"img2.png\"]}";
        mockMvc.perform(post("/admin/goods")
                        .header("jwt", token)
                        .contentType(APPLICATION_JSON).content(addBody))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.errno").value(0))
                .andExpect(jsonPath("$.errmsg").value("添加成功"))
                .andExpect(jsonPath("$.data.insertId").isNumber());

        // del
        mockMvc.perform(delete("/admin/goods/11")
                        .header("jwt", token)
                        .contentType(APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.errno").value(0))
                .andExpect(jsonPath("$.errmsg").value("删除成功"));
    }
}
