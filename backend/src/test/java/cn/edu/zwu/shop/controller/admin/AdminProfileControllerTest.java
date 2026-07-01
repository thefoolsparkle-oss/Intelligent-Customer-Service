package cn.edu.zwu.shop.controller.admin;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import cn.edu.zwu.shop.domain.admin.entity.AdminEntity;
import cn.edu.zwu.shop.domain.admin.mapper.AdminMapper;
import cn.edu.zwu.shop.support.AbstractMysqlIntegrationTest;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.http.MediaType.APPLICATION_JSON;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

class AdminProfileControllerTest extends AbstractMysqlIntegrationTest {

    @Autowired
    private AdminMapper adminMapper;

    @Test
    void profileShouldReturnLegacyFields() throws Exception {
        String token = loginAsAdmin();
        mockMvc.perform(get("/admin/profile").header("jwt", token))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.errno").value(0))
                .andExpect(jsonPath("$.data.id").value(1))
                .andExpect(jsonPath("$.data.username").value("admin"))
                .andExpect(jsonPath("$.data.salt").value("ItCast"))
                .andExpect(jsonPath("$.data.avatar").value(""));
    }

    @Test
    void changePasswordShouldInvalidateOldPasswordAndAcceptNewPassword() throws Exception {
        String token = loginAsAdmin();
        mockMvc.perform(put("/admin/profile/password")
                        .header("jwt", token)
                        .contentType(APPLICATION_JSON)
                        .content("{\"password\":\"654321\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.errno").value(0))
                .andExpect(jsonPath("$.errmsg").value("密码修改完成"));

        mockMvc.perform(post("/admin/login")
                        .contentType(APPLICATION_JSON)
                        .content("{\"username\":\"admin\",\"password\":\"123456\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.errno").value(1000))
                .andExpect(jsonPath("$.errmsg").value("用户名或密码有误！"));

        mockMvc.perform(post("/admin/login")
                        .contentType(APPLICATION_JSON)
                        .content("{\"username\":\"admin\",\"password\":\"654321\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.errno").value(0))
                .andExpect(jsonPath("$.data.token").isString());
    }

    @Test
    void changeAvatarShouldStoreRelativePathAndExposeAbsolutePath() throws Exception {
        String token = loginAsAdmin();
        String relativePath = "static/uploads/admin_avatar/2026/06/avatar.png";

        mockMvc.perform(put("/admin/profile/avatar")
                        .header("jwt", token)
                        .contentType(APPLICATION_JSON)
                        .content("{\"avatar\":\"" + relativePath + "\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.errno").value(0))
                .andExpect(jsonPath("$.errmsg").value("头像修改完成"));

        AdminEntity stored = adminMapper.selectOne(new LambdaQueryWrapper<AdminEntity>().eq(AdminEntity::getUsername, "admin"));
        assertThat(stored.getAvatar()).isEqualTo(relativePath);

        mockMvc.perform(get("/admin/profile").header("jwt", token))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.avatar").value(shopProperties.getStaticUrl() + relativePath));
    }
}
