package cn.edu.zwu.shop.controller.home;

import cn.edu.zwu.shop.support.AbstractMysqlIntegrationTest;
import org.junit.jupiter.api.Test;

import static org.springframework.http.MediaType.APPLICATION_JSON;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

class HomeAuthControllerTest extends AbstractMysqlIntegrationTest {

    @Test
    void loginShouldReturnTokenForValidCredentials() throws Exception {
        mockMvc.perform(post("/home/login")
                        .contentType(APPLICATION_JSON)
                        .content("{\"username\":\"demo1\",\"password\":\"123456\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.errno").value(0))
                .andExpect(jsonPath("$.data.token").isString());
    }

    @Test
    void registerShouldCreateUserAndReturnToken() throws Exception {
        mockMvc.perform(post("/home/register")
                        .contentType(APPLICATION_JSON)
                        .content("{\"username\":\"newtest\",\"password\":\"test123\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.errno").value(0))
                .andExpect(jsonPath("$.data.id").isNumber())
                .andExpect(jsonPath("$.data.token").isString())
                .andExpect(jsonPath("$.data.username").value("newtest"))
                .andExpect(jsonPath("$.data.avatar").value(""));
    }

    @Test
    void registerShouldRejectDuplicateUsername() throws Exception {
        mockMvc.perform(post("/home/register")
                        .contentType(APPLICATION_JSON)
                        .content("{\"username\":\"demo1\",\"password\":\"test123\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.errno").value(1000))
                .andExpect(jsonPath("$.errmsg").value("用户名已存在"));
    }

    @Test
    void userEndpointShouldRequireAuth() throws Exception {
        mockMvc.perform(get("/home/user"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.errno").value(2))
                .andExpect(jsonPath("$.errmsg").value("用户未登录或登录已过期"));
    }
}
