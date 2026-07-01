package cn.edu.zwu.shop.common.security;

import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

class PasswordHashServiceTest {

    private final PasswordHashService passwordHashService = new PasswordHashService();

    @Test
    void shouldMatchLegacyDoubleMd5Hash() {
        assertThat(passwordHashService.hash("123456", "ItCast"))
                .isEqualTo("61fcefcdc467b9688fa5f72b4e7e78c6");
    }
}
