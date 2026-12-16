package com.medcare.doctor_platform.controller;

import org.junit.jupiter.api.Test;
import org.springframework.http.MediaType;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

class DoctorProfileControllerTest extends AbstractControllerTest {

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
}
