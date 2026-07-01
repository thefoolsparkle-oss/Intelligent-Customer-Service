package cn.edu.zwu.shop.controller.admin;

import com.fasterxml.jackson.databind.JsonNode;
import cn.edu.zwu.shop.support.AbstractMysqlIntegrationTest;
import org.junit.jupiter.api.Test;
import org.springframework.mock.web.MockMultipartFile;

import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.multipart;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

class AdminUploadControllerTest extends AbstractMysqlIntegrationTest {

    @Test
    void uploadShouldPersistFileAndReturnUrlAndSavePath() throws Exception {
        String token = loginAsAdmin();
        MockMultipartFile file = new MockMultipartFile("file", "apple.jpeg", "image/jpeg", "demo-image".getBytes());

        String content = mockMvc.perform(multipart("/admin/upload/picture")
                        .file(file)
                        .param("type", "category_picture")
                        .header("jwt", token))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.errno").value(0))
                .andExpect(jsonPath("$.data.url").isString())
                .andExpect(jsonPath("$.data.savepath").isString())
                .andReturn()
                .getResponse()
                .getContentAsString();

        JsonNode root = objectMapper.readTree(content);
        String savePath = root.path("data").path("savepath").asText();
        String url = root.path("data").path("url").asText();

        assertThat(savePath).startsWith("static/uploads/category_picture/");
        assertThat(url).isEqualTo(shopProperties.getStaticUrl() + savePath);

        Path stored = Paths.get(shopProperties.getStorageRoot()).resolve(savePath);
        assertThat(Files.exists(stored)).isTrue();
    }

    @Test
    void uploadShouldRejectUnknownType() throws Exception {
        String token = loginAsAdmin();
        MockMultipartFile file = new MockMultipartFile("file", "apple.jpeg", "image/jpeg", "demo-image".getBytes());

        mockMvc.perform(multipart("/admin/upload/picture")
                        .file(file)
                        .param("type", "invalid")
                        .header("jwt", token))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.errno").value(1000))
                .andExpect(jsonPath("$.errmsg").value("type字段设置有误"));
    }

    @Test
    void uploadShouldRejectDisallowedExtension() throws Exception {
        String token = loginAsAdmin();
        MockMultipartFile file = new MockMultipartFile("file", "apple.txt", "text/plain", "demo-image".getBytes());

        mockMvc.perform(multipart("/admin/upload/picture")
                        .file(file)
                        .param("type", "category_picture")
                        .header("jwt", token))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.errno").value(1000))
                .andExpect(jsonPath("$.errmsg").value("文件上传失败，允许的文件扩展名为：.jpg|.jpeg|.webp|.png|.gif"));
    }

    @Test
    void uploadShouldRejectOversizedFile() throws Exception {
        String token = loginAsAdmin();
        MockMultipartFile file = new MockMultipartFile("file", "apple.jpeg", "image/jpeg", new byte[2 * 1024 * 1024 + 1]);

        mockMvc.perform(multipart("/admin/upload/picture")
                        .file(file)
                        .param("type", "category_picture")
                        .header("jwt", token))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.errno").value(1000))
                .andExpect(jsonPath("$.errmsg").value("文件上传失败，允许的文件大小为：2MB"));
    }

    @Test
    void uploadShouldRejectMissingFile() throws Exception {
        String token = loginAsAdmin();

        mockMvc.perform(multipart("/admin/upload/picture")
                        .param("type", "category_picture")
                        .header("jwt", token))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.errno").value(1000))
                .andExpect(jsonPath("$.errmsg").value("文件上传失败"));
    }
}
