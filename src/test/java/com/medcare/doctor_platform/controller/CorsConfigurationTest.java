package com.medcare.doctor_platform.controller;

import org.junit.jupiter.api.Test;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MvcResult;

import java.util.Locale;

import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.options;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

class CorsConfigurationTest extends AbstractControllerTest {

    private static final String WEB_ORIGIN = "https://healthcare-platform-liard.vercel.app";

    @Test
    void preflightForLoginFromTheWebOriginIsAllowed() throws Exception {
        MvcResult result = mockMvc.perform(options("/api/auth/login")
                        .header(HttpHeaders.ORIGIN, WEB_ORIGIN)
                        .header(HttpHeaders.ACCESS_CONTROL_REQUEST_METHOD, "POST")
                        .header(HttpHeaders.ACCESS_CONTROL_REQUEST_HEADERS, "content-type,authorization"))
                .andExpect(status().isOk())
                .andReturn();

        assertAllowedOrigin(result, WEB_ORIGIN);
        assertHeaderContains(result, HttpHeaders.ACCESS_CONTROL_ALLOW_METHODS, "post");
        assertHeaderContains(result, HttpHeaders.ACCESS_CONTROL_ALLOW_HEADERS, "authorization");
    }

    @Test
    void preflightForAProtectedEndpointIsAllowedWithoutAToken() throws Exception {
        MvcResult result = mockMvc.perform(options("/api/users/me")
                        .header(HttpHeaders.ORIGIN, WEB_ORIGIN)
                        .header(HttpHeaders.ACCESS_CONTROL_REQUEST_METHOD, "PUT")
                        .header(HttpHeaders.ACCESS_CONTROL_REQUEST_HEADERS, "authorization,content-type"))
                .andExpect(status().isOk())
                .andReturn();

        assertAllowedOrigin(result, WEB_ORIGIN);
        assertHeaderContains(result, HttpHeaders.ACCESS_CONTROL_ALLOW_METHODS, "put");
    }

    @Test
    void aFailedLoginRequestStillCarriesTheCorsHeader() throws Exception {
        MvcResult result = mockMvc.perform(post("/api/auth/login")
                        .header(HttpHeaders.ORIGIN, "https://example.test")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"email":"nobody@example.com","password":"WrongPassword123","rememberMe":false}
                                """))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.code").value("INVALID_CREDENTIALS"))
                .andReturn();

        assertAllowedOrigin(result, "https://example.test");
    }

    @Test
    void anUnauthorizedResponseStillCarriesTheCorsHeader() throws Exception {
        MvcResult result = mockMvc.perform(get("/api/users/me")
                        .header(HttpHeaders.ORIGIN, WEB_ORIGIN))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.code").value("UNAUTHENTICATED"))
                .andReturn();

        assertAllowedOrigin(result, WEB_ORIGIN);
    }

    @Test
    void aRequestWithoutAnOriginHeaderGetsNoCorsHeader() throws Exception {
        mockMvc.perform(get("/api/specialties"))
                .andExpect(status().isOk())
                .andExpect(header().doesNotExist(HttpHeaders.ACCESS_CONTROL_ALLOW_ORIGIN));
    }

    private void assertAllowedOrigin(MvcResult result, String origin) {
        String header = result.getResponse().getHeader(HttpHeaders.ACCESS_CONTROL_ALLOW_ORIGIN);
        assertNotNull(header, "Missing Access-Control-Allow-Origin header");
        assertTrue("*".equals(header) || origin.equals(header),
                "Unexpected Access-Control-Allow-Origin: " + header);
    }

    private void assertHeaderContains(MvcResult result, String name, String expectedLowercase) {
        String header = result.getResponse().getHeader(name);
        assertNotNull(header, "Missing " + name + " header");
        assertTrue(header.toLowerCase(Locale.ROOT).contains(expectedLowercase),
                name + " should contain '" + expectedLowercase + "', got: " + header);
    }
}
