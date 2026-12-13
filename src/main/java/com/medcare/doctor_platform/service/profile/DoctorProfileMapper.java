package com.medcare.doctor_platform.service.profile;

import com.medcare.doctor_platform.dto.response.DoctorProfileResponse;
import com.medcare.doctor_platform.entity.DoctorProfile;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.Named;

import java.util.Arrays;
import java.util.List;

@Mapper(componentModel = "spring")
public interface DoctorProfileMapper {

    @Mapping(target = "profileId", source = "id")
    @Mapping(target = "specialtyId", source = "specialty.id")
    @Mapping(target = "specialtyName", source = "specialty.name")
    @Mapping(target = "languages", source = "languages", qualifiedByName = "splitLanguages")
    DoctorProfileResponse toResponse(DoctorProfile profile);

    @Named("splitLanguages")
    default List<String> splitLanguages(String languages) {
        if (languages == null || languages.isBlank()) {
            return List.of();
        }
        return Arrays.stream(languages.split(","))
                .map(String::trim)
                .filter(value -> !value.isEmpty())
                .toList();
    }
}
