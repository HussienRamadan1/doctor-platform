package com.medcare.doctor_platform.dto.request;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

import java.math.BigDecimal;
import java.util.List;

public record UpdateDoctorProfileRequest(
        Long specialtyId,
        @Size(max = 60) String licenseNumber,
        @DecimalMin(value = "0.00") @Digits(integer = 8, fraction = 2) BigDecimal consultationFee,
        @Min(0) @Max(70) Integer yearsExperience,
        @Size(max = 2000) String biography,
        @Size(max = 5) List<@NotBlank @Size(max = 20) String> languages,
        @Size(max = 255) String clinicAddress) {
}
