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
class PatientControllerTest {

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
        doctorProfileRepository.deleteAll();
        patientProfileRepository.deleteAll();
        userRepository.deleteAll();
    }

    @Test
    void getMedicalProfileReturnsAnEmptyProfile() throws Exception {
        String token = registerAndLogin("webpatient-profile@example.com", "+966514000001", "PATIENT");

        mockMvc.perform(get("/api/patients/me/medical-profile").header("Authorization", "Bearer " + token))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.profileId").isNumber())
                .andExpect(jsonPath("$.dateOfBirth").isEmpty())
                .andExpect(jsonPath("$.bloodType").isEmpty());
    }

    @Test
    void putMedicalProfileSavesTheHealthData() throws Exception {
        String token = registerAndLogin("webpatient-save@example.com", "+966514000002", "PATIENT");

        mockMvc.perform(put("/api/patients/me/medical-profile")
                        .header("Authorization", "Bearer " + token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"dateOfBirth":"1990-05-12","bloodType":"O+","chronicCondition":"Diabetes",
                                 "drugAllergy":"Penicillin","emergencyContactName":"Sara Ali",
                                 "emergencyContactPhone":"+966514999999","city":"Riyadh"}
                                """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.dateOfBirth").value("1990-05-12"))
                .andExpect(jsonPath("$.bloodType").value("O+"))
                .andExpect(jsonPath("$.emergencyContactName").value("Sara Ali"))
                .andExpect(jsonPath("$.city").value("Riyadh"));
    }

    @Test
    void aDoctorGets403() throws Exception {
        String token = registerAndLogin("webdoctor-blocked@example.com", "+966514000003", "DOCTOR");

        mockMvc.perform(get("/api/patients/me/medical-profile").header("Authorization", "Bearer " + token))
                .andExpect(status().isForbidden())
                .andExpect(jsonPath("$.code").value("FORBIDDEN"));
    }

    @Test
    void putWithoutATokenReturns401() throws Exception {
        mockMvc.perform(put("/api/patients/me/medical-profile")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"bloodType":"O+"}
                                """))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.code").value("UNAUTHENTICATED"));
    }

    @Test
    void aFutureBirthDateReturns422() throws Exception {
        String token = registerAndLogin("webpatient-future@example.com", "+966514000004", "PATIENT");

        mockMvc.perform(put("/api/patients/me/medical-profile")
                        .header("Authorization", "Bearer " + token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"dateOfBirth":"2999-01-01"}
                                """))
                .andExpect(status().isUnprocessableEntity())
                .andExpect(jsonPath("$.code").value("VALIDATION_ERROR"));
    }

    private String registerAndLogin(String email, String phone, String role) throws Exception {
        mockMvc.perform(post("/api/auth/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"fullName":"Sara Khaled","email":"%s","password":"Password123",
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
