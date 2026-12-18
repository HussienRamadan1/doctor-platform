package com.medcare.doctor_platform.controller;

import org.junit.jupiter.api.Test;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MvcResult;

import java.util.List;
import java.util.Map;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

class OpenApiDocumentationTest extends AbstractControllerTest {

    private static final Set<String> EXPECTED_PATHS = Set.of(
            "/api/auth/register",
            "/api/auth/verify-email",
            "/api/auth/resend-verification",
            "/api/auth/login",
            "/api/auth/forgot-password",
            "/api/auth/reset-password",
            "/api/auth/logout",
            "/api/users/me",
            "/api/patients/me/medical-profile",
            "/api/doctor/profile",
            "/api/specialties");

    @Test
    @SuppressWarnings("unchecked")
    void apiDocsIsPublicAndContainsTheApiMetadataAndPaths() throws Exception {
        Map<String, Object> docs = apiDocs();

        assertTrue(String.valueOf(docs.get("openapi")).startsWith("3."),
                "Expected OpenAPI 3.x, got: " + docs.get("openapi"));

        Map<String, Object> info = (Map<String, Object>) docs.get("info");
        assertNotNull(info);
        assertEquals("Enaya Doctor Platform API", info.get("title"));
        assertEquals("1.0.0", info.get("version"));
        assertNotNull(info.get("description"));
        assertFalse(String.valueOf(info.get("description")).isBlank());

        Map<String, Map<String, Object>> paths = (Map<String, Map<String, Object>>) docs.get("paths");
        assertNotNull(paths);
        assertTrue(paths.keySet().containsAll(EXPECTED_PATHS),
                "Missing paths: " + EXPECTED_PATHS.stream().filter(path -> !paths.containsKey(path)).toList());
        assertEquals(EXPECTED_PATHS.size(), paths.size());

        int operations = paths.values().stream().mapToInt(path -> path.size()).sum();
        assertEquals(14, operations);
    }

    @Test
    @SuppressWarnings("unchecked")
    void theBearerSchemeIsRequiredOnlyByProtectedOperations() throws Exception {
        Map<String, Object> docs = apiDocs();

        Map<String, Object> components = (Map<String, Object>) docs.get("components");
        assertNotNull(components);
        Map<String, Object> securitySchemes = (Map<String, Object>) components.get("securitySchemes");
        assertNotNull(securitySchemes);
        Map<String, Object> bearerAuth = (Map<String, Object>) securitySchemes.get("bearerAuth");
        assertNotNull(bearerAuth, "Missing bearerAuth security scheme");
        assertEquals("http", bearerAuth.get("type"));
        assertEquals("bearer", bearerAuth.get("scheme"));
        assertEquals("JWT", bearerAuth.get("bearerFormat"));

        Map<String, Map<String, Object>> paths = (Map<String, Map<String, Object>>) docs.get("paths");

        assertRequiresBearer(paths, "/api/auth/logout", "post");
        assertRequiresBearer(paths, "/api/users/me", "get");
        assertRequiresBearer(paths, "/api/users/me", "put");
        assertRequiresBearer(paths, "/api/patients/me/medical-profile", "get");
        assertRequiresBearer(paths, "/api/patients/me/medical-profile", "put");
        assertRequiresBearer(paths, "/api/doctor/profile", "get");
        assertRequiresBearer(paths, "/api/doctor/profile", "put");

        assertDoesNotRequireBearer(paths, "/api/auth/register", "post");
        assertDoesNotRequireBearer(paths, "/api/auth/verify-email", "post");
        assertDoesNotRequireBearer(paths, "/api/auth/resend-verification", "post");
        assertDoesNotRequireBearer(paths, "/api/auth/login", "post");
        assertDoesNotRequireBearer(paths, "/api/auth/forgot-password", "post");
        assertDoesNotRequireBearer(paths, "/api/auth/reset-password", "post");
        assertDoesNotRequireBearer(paths, "/api/specialties", "get");
    }

    @Test
    void swaggerUiIsPublic() throws Exception {
        MvcResult ui = mockMvc.perform(get("/swagger-ui/index.html"))
                .andExpect(status().isOk())
                .andExpect(content().contentTypeCompatibleWith(MediaType.TEXT_HTML))
                .andReturn();
        String html = ui.getResponse().getContentAsString();
        assertTrue(html.toLowerCase().contains("swagger"), "Swagger UI page should mention swagger");

        MvcResult entryPoint = mockMvc.perform(get("/swagger-ui.html")).andReturn();
        int status = entryPoint.getResponse().getStatus();
        assertTrue(status == 200 || (status >= 300 && status < 400),
                "Expected /swagger-ui.html to be public (2xx/3xx), got " + status);
    }

    @Test
    void securityStillProtectsPrivateEndpoints() throws Exception {
        mockMvc.perform(get("/api/users/me"))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.code").value("UNAUTHENTICATED"));
    }

    @SuppressWarnings("unchecked")
    private Map<String, Object> apiDocs() throws Exception {
        MvcResult result = mockMvc.perform(get("/v3/api-docs"))
                .andExpect(status().isOk())
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_JSON))
                .andReturn();
        return objectMapper.readValue(result.getResponse().getContentAsString(), Map.class);
    }

    private Map<String, Object> operation(Map<String, Map<String, Object>> paths, String path, String method) {
        Map<String, Object> pathItem = paths.get(path);
        assertNotNull(pathItem, "Missing path: " + path);
        Map<String, Object> operation = (Map<String, Object>) pathItem.get(method);
        assertNotNull(operation, "Missing operation: " + method.toUpperCase() + " " + path);
        return operation;
    }

    private void assertRequiresBearer(Map<String, Map<String, Object>> paths, String path, String method) {
        Map<String, Object> operation = operation(paths, path, method);
        assertTrue(requiresBearerAuth(operation),
                method.toUpperCase() + " " + path + " should require bearerAuth");
    }

    private void assertDoesNotRequireBearer(Map<String, Map<String, Object>> paths, String path, String method) {
        Map<String, Object> operation = operation(paths, path, method);
        assertFalse(requiresBearerAuth(operation),
                method.toUpperCase() + " " + path + " should not require bearerAuth");
    }

    private boolean requiresBearerAuth(Map<String, Object> operation) {
        Object security = operation.get("security");
        if (!(security instanceof List<?> requirements)) {
            return false;
        }
        return requirements.stream()
                .anyMatch(requirement -> requirement instanceof Map<?, ?> map && map.containsKey("bearerAuth"));
    }
}
