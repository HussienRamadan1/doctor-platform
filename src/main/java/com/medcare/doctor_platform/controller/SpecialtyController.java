package com.medcare.doctor_platform.controller;

import com.medcare.doctor_platform.dto.response.SpecialtyResponse;
import com.medcare.doctor_platform.repository.SpecialtyRepository;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Sort;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/specialties")
@Tag(name = "Specialties", description = "Public list of medical specialties.")
@RequiredArgsConstructor
public class SpecialtyController {

    private final SpecialtyRepository specialtyRepository;

    @GetMapping
    public List<SpecialtyResponse> list() {
        return specialtyRepository.findAll(Sort.by("name")).stream()
                .map(specialty -> new SpecialtyResponse(specialty.getId(), specialty.getName()))
                .toList();
    }
}
