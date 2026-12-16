package com.medcare.doctor_platform.config;

import com.medcare.doctor_platform.entity.Specialty;
import com.medcare.doctor_platform.repository.SpecialtyRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.stereotype.Component;

import java.util.List;

/**
 * Adds the starting specialty list. A name that exists is skipped, so a restart adds nothing.
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class SpecialtySeeder implements ApplicationRunner {

    static final List<String> DEFAULT_SPECIALTIES = List.of(
            "طب عام",
            "أطفال",
            "باطنية",
            "جلدية",
            "نساء وتوليد",
            "عظام",
            "أنف وأذن وحنجرة",
            "عيون",
            "أسنان",
            "طب نفسي");

    private final SpecialtyRepository specialtyRepository;

    @Override
    public void run(ApplicationArguments args) {
        int added = 0;
        for (String name : DEFAULT_SPECIALTIES) {
            if (!specialtyRepository.existsByName(name)) {
                specialtyRepository.save(Specialty.builder().name(name).build());
                added++;
            }
        }
        if (added > 0) {
            log.info("Specialty seed added {} specialties.", added);
        }
    }
}
