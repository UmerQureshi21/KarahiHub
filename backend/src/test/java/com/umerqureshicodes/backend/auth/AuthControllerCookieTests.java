package com.umerqureshicodes.backend.auth;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Test;
import org.springframework.http.HttpHeaders;

// The refresh cookie's Secure/SameSite flags must follow config (prod vs local dev).
// logout() doesn't touch AuthService, so no mock is needed.
class AuthControllerCookieTests {

    @Test
    void refresh_cookie_is_secure_and_samesite_none_when_configured() {
        AuthController controller = new AuthController(null, true, "None");

        String cookie = controller.logout().getHeaders().getFirst(HttpHeaders.SET_COOKIE);

        assertThat(cookie).contains("Secure").contains("SameSite=None").contains("HttpOnly");
    }

    @Test
    void refresh_cookie_is_not_secure_for_local_dev() {
        AuthController controller = new AuthController(null, false, "Lax");

        String cookie = controller.logout().getHeaders().getFirst(HttpHeaders.SET_COOKIE);

        assertThat(cookie).doesNotContain("Secure").contains("SameSite=Lax");
    }
}
