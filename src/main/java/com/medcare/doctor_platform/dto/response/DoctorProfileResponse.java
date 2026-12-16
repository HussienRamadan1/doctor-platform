package com.medcare.doctor_platform.dto.response;

import java.math.BigDecimal;
import java.util.List;

public record DoctorProfileResponse(
        Long profileId,
        Long specialtyId,
        String specialtyName,
        String licenseNumber,
        BigDecimal consultationFee,
        Integer yearsExperience,
        String biography,
        List<String> languages,
        String clinicAddress,
        boolean verified,
        boolean homeVisitsAvailable,
        BigDecimal ratingAverage,
        int ratingCount) {
}
