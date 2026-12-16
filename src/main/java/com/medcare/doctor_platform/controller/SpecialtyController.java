package com.medcare.doctor_platform.controller;

import com.medcare.doctor_platform.dto.response.SpecialtyResponse;
import com.medcare.doctor_platform.repository.SpecialtyRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Sort;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/specialties")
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
