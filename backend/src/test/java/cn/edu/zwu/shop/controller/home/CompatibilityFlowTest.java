package cn.edu.zwu.shop.controller.home;

import cn.edu.zwu.shop.support.AbstractMysqlIntegrationTest;
import org.junit.jupiter.api.Test;

import static org.springframework.http.MediaType.APPLICATION_JSON;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

class CompatibilityFlowTest extends AbstractMysqlIntegrationTest {

    @Test
    void frontendPageFlowShouldMatchDocumentedFields() throws Exception {
        // POST /home/login
        String loginContent = mockMvc.perform(post("/home/login")
                        .contentType(APPLICATION_JSON)
                        .content("{\"username\":\"demo1\",\"password\":\"123456\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.errno").value(0))
                .andExpect(jsonPath("$.errmsg").value("登录成功"))
                .andExpect(jsonPath("$.data.token").exists())
                .andReturn().getResponse().getContentAsString();

        com.jayway.jsonpath.JsonPath.parse(loginContent).read("$.data.token", String.class);

        // GET /home/user
        String token = objectMapper.readTree(loginContent).path("data").path("token").asText();
        mockMvc.perform(get("/home/user").header("jwt", token))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.errno").value(0))
                .andExpect(jsonPath("$.data.username").exists())
                .andExpect(jsonPath("$.data.avatar").exists());

        // GET /home/category/list
        mockMvc.perform(get("/home/category"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.errno").value(0))
                .andExpect(jsonPath("$.data[0].id").exists())
                .andExpect(jsonPath("$.data[0].name").exists())
                .andExpect(jsonPath("$.data[0].pid").exists())
                .andExpect(jsonPath("$.data[0].picture").exists());

        // GET /home/goods/list
        mockMvc.perform(get("/home/goods?category_id=7&pagesize=4&last_id=0"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.errno").value(0));

        // GET /home/goods?id=
        mockMvc.perform(get("/home/goods/10"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.errno").value(0))
                .andExpect(jsonPath("$.data.id").exists())
                .andExpect(jsonPath("$.data.name").exists())
                .andExpect(jsonPath("$.data.price").exists())
                .andExpect(jsonPath("$.data.picture").exists())
                .andExpect(jsonPath("$.data.stock").exists())
                .andExpect(jsonPath("$.data.spec").exists())
                .andExpect(jsonPath("$.data.description").exists());

        // GET /home/goods/album
        mockMvc.perform(get("/home/goods/album?goods_id=10"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.errno").value(0));

        // GET /home/goods/cart
        mockMvc.perform(get("/home/goods/cart?ids=10,7"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.errno").value(0))
                .andExpect(jsonPath("$.data.length()").value(2));
    }
}
