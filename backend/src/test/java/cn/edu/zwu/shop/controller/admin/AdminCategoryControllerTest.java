package cn.edu.zwu.shop.controller.admin;

import cn.edu.zwu.shop.support.AbstractMysqlIntegrationTest;
import org.junit.jupiter.api.Test;

import static org.springframework.http.MediaType.APPLICATION_JSON;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

class AdminCategoryControllerTest extends AbstractMysqlIntegrationTest {

    @Test
    void listShouldOnlyPrefixNonEmptyPicture() throws Exception {
        String token = loginAsAdmin();
        mockMvc.perform(get("/admin/category").header("jwt", token))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.errno").value(0))
                .andExpect(jsonPath("$.data[0].picture").value(""))
                .andExpect(jsonPath("$.data[1].picture").value(shopProperties.getStaticUrl() + "static/image/category/clothes/jackets.png"));
    }

    @Test
    void getMissingShouldReturnEmptyObject() throws Exception {
        String token = loginAsAdmin();
        mockMvc.perform(get("/admin/category/9999").header("jwt", token))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data").isMap());
    }

    @Test
    void addSaveDelFlow() throws Exception {
        String token = loginAsAdmin();

        // add
        String addBody = "{\"name\":\"测试分类\",\"picture\":\"\",\"pid\":0}";
        mockMvc.perform(post("/admin/category")
                        .header("jwt", token)
                        .contentType(APPLICATION_JSON).content(addBody))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.errno").value(0))
                .andExpect(jsonPath("$.errmsg").value("新增成功"))
                .andExpect(jsonPath("$.data.insertId").isNumber());

        String saveBody = "{\"name\":\"更新名称\",\"picture\":\"static/image/test.png\",\"pid\":0}";
        // save
        mockMvc.perform(put("/admin/category/1")
                        .header("jwt", token)
                        .contentType(APPLICATION_JSON).content(saveBody))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.errno").value(0))
                .andExpect(jsonPath("$.errmsg").value("修改成功"));

        // del
        mockMvc.perform(delete("/admin/category/2")
                        .header("jwt", token)
                        .contentType(APPLICATION_JSON))
                .andExpect(jsonPath("$.errno").value(0))
                .andExpect(jsonPath("$.errmsg").value("删除成功"));
    }

    @Test
    void addShouldRejectInvalidParent() throws Exception {
        String token = loginAsAdmin();
        mockMvc.perform(post("/admin/category")
                        .header("jwt", token)
                        .contentType(APPLICATION_JSON)
                        .content("{\"name\":\"test\",\"pid\":9999}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.errno").value(1000))
                .andExpect(jsonPath("$.errmsg").value("上级分类有误"));
    }

    @Test
    void delMissingShouldFail() throws Exception {
        String token = loginAsAdmin();
        mockMvc.perform(delete("/admin/category/9999")
                        .header("jwt", token)
                        .contentType(APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.errno").value(1000))
                .andExpect(jsonPath("$.errmsg").value("删除失败，分类不存在"));
    }
}
