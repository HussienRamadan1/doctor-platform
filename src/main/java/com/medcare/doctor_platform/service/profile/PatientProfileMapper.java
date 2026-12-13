package com.medcare.doctor_platform.service.profile;

import com.medcare.doctor_platform.dto.response.PatientProfileResponse;
import com.medcare.doctor_platform.entity.PatientProfile;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper(componentModel = "spring")
public interface PatientProfileMapper {

    @Mapping(target = "profileId", source = "id")
    PatientProfileResponse toResponse(PatientProfile profile);
}
