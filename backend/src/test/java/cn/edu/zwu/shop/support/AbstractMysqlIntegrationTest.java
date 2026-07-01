package cn.edu.zwu.shop.support;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import cn.edu.zwu.shop.common.properties.ShopProperties;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.springframework.test.context.jdbc.Sql;
import org.springframework.test.web.servlet.MockMvc;
import org.testcontainers.containers.MySQLContainer;

import static org.springframework.http.MediaType.APPLICATION_JSON;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@Sql(scripts = "/db/shop.sql", executionPhase = Sql.ExecutionPhase.BEFORE_TEST_METHOD)
public abstract class AbstractMysqlIntegrationTest {

    private static final boolean USE_LOCAL = Boolean.parseBoolean(System.getProperty("shop.test.use-local", "false"));

    private static final MySQLContainer<?> MYSQL = new MySQLContainer<>("mysql:8.4")
            .withDatabaseName("shop")
            .withUsername("root")
            .withPassword("123456");

    static {
        if (!USE_LOCAL) {
            MYSQL.start();
        }
    }

    @Autowired
    protected MockMvc mockMvc;

    @Autowired
    protected ObjectMapper objectMapper;

    @Autowired
    protected ShopProperties shopProperties;

    @DynamicPropertySource
    static void mysqlProperties(DynamicPropertyRegistry registry) {
        if (!USE_LOCAL) {
            registry.add("spring.datasource.url", MYSQL::getJdbcUrl);
            registry.add("spring.datasource.username", MYSQL::getUsername);
            registry.add("spring.datasource.password", MYSQL::getPassword);
            registry.add("spring.datasource.driver-class-name", MYSQL::getDriverClassName);
        } else {
            // 本地模式：显式提供 datasource 四项基本属性，避免某些环境下 Spring Boot
            // 无法从 application.yml 解析出 URL/驱动（例如测试运行器隔离配置时）。
            // 默认值与 application.yml 保持一致，可通过系统属性覆盖。
            registry.add("spring.datasource.url",
                    () -> System.getProperty("shop.test.local-url",
                            "jdbc:mysql://localhost:3306/demo3?useUnicode=true&characterEncoding=utf-8&serverTimezone=Asia/Shanghai"));
            registry.add("spring.datasource.username",
                    () -> System.getProperty("shop.test.local-username", "shop"));
            registry.add("spring.datasource.password",
                    () -> System.getProperty("shop.test.local-password", "123456"));
            registry.add("spring.datasource.driver-class-name",
                    () -> System.getProperty("shop.test.local-driver-class-name", "com.mysql.cj.jdbc.Driver"));
        }
        // 防止 MediaUrlResolver.toAbsolute() 产生 "nullstatic/..." 前缀
        registry.add("shop.static-url", () -> "http://127.0.0.1:8080/");
    }

    protected String loginAsAdmin() throws Exception {
        return loginAsAdmin("admin", "123456");
    }

    protected String loginAsAdmin(String username, String password) throws Exception {
        String body = "{\"username\":\"" + username + "\",\"password\":\"" + password + "\"}";
        String content = mockMvc.perform(post("/admin/login")
                        .contentType(APPLICATION_JSON)
                        .content(body))
                .andExpect(status().isOk())
                .andReturn()
                .getResponse()
                .getContentAsString();
        JsonNode root = objectMapper.readTree(content);
        return root.path("data").path("token").asText();
    }

    protected String loginAsHome(String username, String password) throws Exception {
        String body = "{\"username\":\"" + username + "\",\"password\":\"" + password + "\"}";
        String content = mockMvc.perform(post("/home/login")
                        .contentType(APPLICATION_JSON)
                        .content(body))
                .andExpect(status().isOk())
                .andReturn()
                .getResponse()
                .getContentAsString();
        JsonNode root = objectMapper.readTree(content);
        return root.path("data").path("token").asText();
    }
}
