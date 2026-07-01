package cn.edu.zwu.shop.controller.admin;

import cn.edu.zwu.shop.support.AbstractMysqlIntegrationTest;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.test.web.servlet.MockMvc;

import static org.springframework.http.MediaType.APPLICATION_JSON;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

class AdminRecommendControllerTest extends AbstractMysqlIntegrationTest {

    private String token;

    @Autowired
    private MockMvc mockMvc;

    @BeforeEach
    void setUp() throws Exception {
        token = loginAsAdmin();
    }

    @Test
    void generate_shouldReturn200WithValidUserId() throws Exception {
        mockMvc.perform(get("/admin/recommend/generate")
                        .header("jwt", token)
                        .param("userId", "1")
                        .param("topN", "5")
                        .accept(APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.errno").value(0));
    }

    @Test
    void generate_shouldReturn200WithDefaultParams() throws Exception {
        mockMvc.perform(get("/admin/recommend/generate")
                        .header("jwt", token)
                        .accept(APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.errno").value(0));
    }

    @Test
    void strategies_shouldReturn200WithValidUserId() throws Exception {
        mockMvc.perform(get("/admin/recommend/strategies")
                        .header("jwt", token)
                        .param("userId", "1")
                        .param("topN", "5")
                        .accept(APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.errno").value(0));
    }
}
