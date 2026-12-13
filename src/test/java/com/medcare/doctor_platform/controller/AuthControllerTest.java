package com.medcare.doctor_platform.controller;

import com.medcare.doctor_platform.entity.User;
import com.medcare.doctor_platform.entity.UserRole;
import com.medcare.doctor_platform.entity.UserStatus;
import com.medcare.doctor_platform.repository.DoctorProfileRepository;
import com.medcare.doctor_platform.repository.PatientProfileRepository;
import com.medcare.doctor_platform.repository.UserRepository;
import com.medcare.doctor_platform.service.auth.VerificationMailService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;
import tools.jackson.databind.ObjectMapper;

import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.verify;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
class AuthControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private PatientProfileRepository patientProfileRepository;

    @Autowired
    private DoctorProfileRepository doctorProfileRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @MockitoBean
    private VerificationMailService mailService;

    @BeforeEach
    void cleanDatabase() {
        patientProfileRepository.deleteAll();
        doctorProfileRepository.deleteAll();
        userRepository.deleteAll();
    }

    @Test
    void registerReturns201WithProfileId() throws Exception {
        mockMvc.perform(post("/api/auth/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(patientBody("web1@example.com", "+966500000300")))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.userId").isNumber())
                .andExpect(jsonPath("$.profileId").isNumber())
                .andExpect(jsonPath("$.emailVerified").value(false));

        assertEquals(1L, patientProfileRepository.count());
        assertEquals(0L, doctorProfileRepository.count());
    }

    @Test
    void registerRejectsAdminRoleWith422() throws Exception {
        mockMvc.perform(post("/api/auth/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"fullName":"Admin","email":"webadmin@example.com","password":"Password123",
                                 "phone":"+966500000301","role":"ADMIN","acceptTerms":true}
                                """))
                .andExpect(status().isUnprocessableEntity())
                .andExpect(jsonPath("$.code").value("VALIDATION_ERROR"));

        assertEquals(0L, userRepository.count());
    }

    @Test
    void registerRejectsShortPasswordWith422() throws Exception {
        mockMvc.perform(post("/api/auth/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"fullName":"Short","email":"short@example.com","password":"short",
                                 "phone":"+966500000302","role":"PATIENT","acceptTerms":true}
                                """))
                .andExpect(status().isUnprocessableEntity())
                .andExpect(jsonPath("$.fieldErrors[0].field").value("password"));
    }

    @Test
    void meWithoutTokenReturns401InTheUnifiedFormat() throws Exception {
        mockMvc.perform(get("/api/users/me"))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.code").value("UNAUTHENTICATED"))
                .andExpect(jsonPath("$.message").exists());
    }

    @Test
    void fullFlowRegisterVerifyLoginMeLogout() throws Exception {
        mockMvc.perform(post("/api/auth/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(patientBody("flow@example.com", "+966500000303")))
                .andExpect(status().isCreated());

        String code = capturedCode("flow@example.com");
        mockMvc.perform(post("/api/auth/verify-email")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"email":"flow@example.com","code":"%s"}
                                """.formatted(code)))
                .andExpect(status().isOk());

        MvcResult login = mockMvc.perform(post("/api/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"email":"flow@example.com","password":"Password123","rememberMe":false}
                                """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.profileId").isNumber())
                .andExpect(jsonPath("$.emailVerified").value(true))
                .andReturn();

        String token = tokenOf(login);

        mockMvc.perform(get("/api/users/me").header("Authorization", "Bearer " + token))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.email").value("flow@example.com"))
                .andExpect(jsonPath("$.profileId").isNumber());

        mockMvc.perform(put("/api/users/me")
                        .header("Authorization", "Bearer " + token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"visitNotifications":false,"marketingNotifications":true,
                                 "locationSharingAllowed":true,"email":"changed@example.com"}
                                """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.marketingNotifications").value(true))
                .andExpect(jsonPath("$.email").value("flow@example.com"));

        mockMvc.perform(post("/api/auth/logout").header("Authorization", "Bearer " + token))
                .andExpect(status().isOk());

        mockMvc.perform(get("/api/users/me").header("Authorization", "Bearer " + token))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void doctorMeReturnsTheDoctorProfileId() throws Exception {
        mockMvc.perform(post("/api/auth/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"fullName":"Omar Khaled","email":"webdoctor@example.com","password":"Password123",
                                 "phone":"+966500000304","role":"DOCTOR","acceptTerms":true}
                                """))
                .andExpect(status().isCreated());

        MvcResult login = mockMvc.perform(post("/api/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"email":"webdoctor@example.com","password":"Password123","rememberMe":false}
                                """))
                .andExpect(status().isOk())
                .andReturn();

        String token = tokenOf(login);
        Long expectedProfileId = doctorProfileRepository.findAll().get(0).getId();

        MvcResult me = mockMvc.perform(get("/api/users/me").header("Authorization", "Bearer " + token))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.role").value("DOCTOR"))
                .andReturn();

        assertEquals(String.valueOf(expectedProfileId), String.valueOf(bodyOf(me).get("profileId")));
    }

    @Test
    void adminLoginAndMeReturnNullProfileId() throws Exception {
        userRepository.save(User.builder()
                .fullName("System Admin")
                .email("webadmin2@example.com")
                .passwordHash(passwordEncoder.encode("Password123"))
                .phone("+966500000305")
                .role(UserRole.ADMIN)
                .status(UserStatus.ACTIVE)
                .emailVerified(true)
                .visitNotifications(true)
                .build());

        MvcResult login = mockMvc.perform(post("/api/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"email":"webadmin2@example.com","password":"Password123","rememberMe":false}
                                """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.role").value("ADMIN"))
                .andReturn();

        assertNull(bodyOf(login).get("profileId"));

        String token = tokenOf(login);
        MvcResult me = mockMvc.perform(get("/api/users/me").header("Authorization", "Bearer " + token))
                .andExpect(status().isOk())
                .andReturn();
        assertNull(bodyOf(me).get("profileId"));
    }

    @Test
    void resendBeforeTheCooldownReturns429() throws Exception {
        mockMvc.perform(post("/api/auth/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(patientBody("webresend@example.com", "+966500000306")))
                .andExpect(status().isCreated());

        mockMvc.perform(post("/api/auth/resend-verification")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"email":"webresend@example.com"}
                                """))
                .andExpect(status().isTooManyRequests())
                .andExpect(jsonPath("$.code").value("RESEND_TOO_SOON"));
    }

    @Test
    void logoutWithoutTokenReturns401() throws Exception {
        mockMvc.perform(post("/api/auth/logout"))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.code").value("UNAUTHENTICATED"));
    }

    @Test
    void forgotPasswordAlwaysReturnsTheSameMessage() throws Exception {
        mockMvc.perform(post("/api/auth/forgot-password")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"email":"unknown@example.com"}
                                """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.message").exists());
    }

    private String capturedCode(String email) {
        ArgumentCaptor<String> code = ArgumentCaptor.forClass(String.class);
        verify(mailService).sendVerificationCode(eq(email), code.capture());
        String value = code.getValue();
        assertNotNull(value);
        return value;
    }

    private String tokenOf(MvcResult result) throws Exception {
        return String.valueOf(bodyOf(result).get("accessToken"));
    }

    @SuppressWarnings("unchecked")
    private Map<String, Object> bodyOf(MvcResult result) throws Exception {
        return objectMapper.readValue(result.getResponse().getContentAsString(), Map.class);
    }

    private String patientBody(String email, String phone) {
        return """
                {"fullName":"Sara Hassan","email":"%s","password":"Password123",
                 "phone":"%s","role":"PATIENT","acceptTerms":true}
                """.formatted(email, phone);
    }
}
