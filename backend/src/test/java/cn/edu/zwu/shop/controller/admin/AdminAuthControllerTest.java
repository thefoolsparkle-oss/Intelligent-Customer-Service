package cn.edu.zwu.shop.controller.admin;

import cn.edu.zwu.shop.support.AbstractMysqlIntegrationTest;
import org.junit.jupiter.api.Test;

import static org.springframework.http.MediaType.APPLICATION_JSON;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

class AdminAuthControllerTest extends AbstractMysqlIntegrationTest {

    @Test
    void loginShouldReturnLegacyTokenEnvelope() throws Exception {
        mockMvc.perform(post("/admin/login")
                        .contentType(APPLICATION_JSON)
                        .content("{\"username\":\"admin\",\"password\":\"123456\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.errno").value(0))
                .andExpect(jsonPath("$.errmsg").value("登录成功"))
                .andExpect(jsonPath("$.data.token").isString());
    }

    @Test
    void loginShouldFailWhenUserDoesNotExist() throws Exception {
        mockMvc.perform(post("/admin/login")
                        .contentType(APPLICATION_JSON)
                        .content("{\"username\":\"missing\",\"password\":\"123456\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.errno").value(1000))
                .andExpect(jsonPath("$.errmsg").value("用户名或密码有误！"));
    }

    @Test
    void loginShouldFailWhenPasswordIsWrong() throws Exception {
        mockMvc.perform(post("/admin/login")
                        .contentType(APPLICATION_JSON)
                        .content("{\"username\":\"admin\",\"password\":\"wrong\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.errno").value(1000))
                .andExpect(jsonPath("$.errmsg").value("用户名或密码有误！"));
    }

    @Test
    void profileShouldRequireJwtHeader() throws Exception {
        mockMvc.perform(get("/admin/admin"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.errno").value(2))
                .andExpect(jsonPath("$.errmsg").value("用户未登录或登录已过期"));
    }
}
