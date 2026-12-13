package com.medcare.doctor_platform.controller;

import com.medcare.doctor_platform.repository.DoctorProfileRepository;
import com.medcare.doctor_platform.repository.PatientProfileRepository;
import com.medcare.doctor_platform.repository.UserRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;
import tools.jackson.databind.ObjectMapper;

import java.util.Map;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
class DoctorProfileControllerTest {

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

    @BeforeEach
    void cleanDatabase() {
        patientProfileRepository.deleteAll();
        doctorProfileRepository.deleteAll();
        userRepository.deleteAll();
    }

    @Test
    void getProfileBeforeFillingReturnsAnEmptyProfile() throws Exception {
        String token = registerAndLogin("webdoctor-profile@example.com", "+966512000001", "DOCTOR");

        mockMvc.perform(get("/api/doctor/profile").header("Authorization", "Bearer " + token))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.profileId").isNumber())
                .andExpect(jsonPath("$.verified").value(false))
                .andExpect(jsonPath("$.specialtyId").isEmpty())
                .andExpect(jsonPath("$.languages").isEmpty());
    }

    @Test
    void getProfileAsAPatientReturns403() throws Exception {
        String token = registerAndLogin("webpatient-doctor-profile@example.com", "+966512000003", "PATIENT");

        mockMvc.perform(get("/api/doctor/profile").header("Authorization", "Bearer " + token))
                .andExpect(status().isForbidden())
                .andExpect(jsonPath("$.code").value("FORBIDDEN"));
    }

    @Test
    void putProfileWithoutATokenReturns401() throws Exception {
        mockMvc.perform(put("/api/doctor/profile")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"licenseNumber":"LIC-500"}
                                """))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.code").value("UNAUTHENTICATED"));
    }

    private String registerAndLogin(String email, String phone, String role) throws Exception {
        mockMvc.perform(post("/api/auth/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"fullName":"Omar Khaled","email":"%s","password":"Password123",
                                 "phone":"%s","role":"%s","acceptTerms":true}
                                """.formatted(email, phone, role)))
                .andExpect(status().isCreated());

        MvcResult login = mockMvc.perform(post("/api/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"email":"%s","password":"Password123","rememberMe":false}
                                """.formatted(email)))
                .andExpect(status().isOk())
                .andReturn();

        return String.valueOf(bodyOf(login).get("accessToken"));
    }

    @SuppressWarnings("unchecked")
    private Map<String, Object> bodyOf(MvcResult result) throws Exception {
        return objectMapper.readValue(result.getResponse().getContentAsString(), Map.class);
    }
}
