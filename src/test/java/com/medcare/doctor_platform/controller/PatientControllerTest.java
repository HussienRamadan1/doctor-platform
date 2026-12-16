package com.medcare.doctor_platform.controller;

import org.junit.jupiter.api.Test;
import org.springframework.http.MediaType;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

class PatientControllerTest extends AbstractControllerTest {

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
                                 "emergencyContactPhone":"+966514999999","city":"Riyadh",
                                 "governorate":"منطقة الرياض"}
                                """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.dateOfBirth").value("1990-05-12"))
                .andExpect(jsonPath("$.bloodType").value("O+"))
                .andExpect(jsonPath("$.emergencyContactName").value("Sara Ali"))
                .andExpect(jsonPath("$.city").value("Riyadh"))
                .andExpect(jsonPath("$.governorate").value("منطقة الرياض"));
    }

    @Test
    void putMedicalProfileClearsAnEmptyEmergencyContactPhone() throws Exception {
        String token = registerAndLogin("webpatient-clear-phone@example.com", "+966514000005", "PATIENT");

        mockMvc.perform(put("/api/patients/me/medical-profile")
                        .header("Authorization", "Bearer " + token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"emergencyContactPhone":"+966514999999"}
                                """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.emergencyContactPhone").value("+966514999999"));

        mockMvc.perform(put("/api/patients/me/medical-profile")
                        .header("Authorization", "Bearer " + token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"emergencyContactPhone":""}
                                """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.emergencyContactPhone").isEmpty());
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
}
