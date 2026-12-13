package com.medcare.doctor_platform.service.profile;

import com.medcare.doctor_platform.dto.response.DoctorProfileResponse;
import com.medcare.doctor_platform.entity.DoctorProfile;
import com.medcare.doctor_platform.entity.Specialty;
import org.junit.jupiter.api.Test;
import org.mapstruct.factory.Mappers;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;

class DoctorProfileMapperTest {

    private final DoctorProfileMapper mapper = Mappers.getMapper(DoctorProfileMapper.class);

    @Test
    void aProfileWithoutASpecialtyHasNullSpecialtyFields() {
        DoctorProfile profile = DoctorProfile.builder()
                .id(5L)
                .languages("arabic, english")
                .build();

        DoctorProfileResponse response = mapper.toResponse(profile);

        assertEquals(5L, response.profileId());
        assertNull(response.specialtyId());
        assertNull(response.specialtyName());
        assertEquals(List.of("arabic", "english"), response.languages());
    }

    @Test
    void theSpecialtyIsCopiedAndBlankLanguagesBecomeAnEmptyList() {
        Specialty specialty = Specialty.builder().id(7L).name("طب عام").build();
        DoctorProfile profile = DoctorProfile.builder()
                .id(6L)
                .specialty(specialty)
                .languages("   ")
                .build();

        DoctorProfileResponse response = mapper.toResponse(profile);

        assertEquals(7L, response.specialtyId());
        assertEquals("طب عام", response.specialtyName());
        assertEquals(List.of(), response.languages());
    }
}
