package com.medcare.doctor_platform.config;

import com.medcare.doctor_platform.repository.SpecialtyRepository;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

@SpringBootTest
class SpecialtySeederTest {

    @Autowired
    private SpecialtySeeder specialtySeeder;

    @Autowired
    private SpecialtyRepository specialtyRepository;

    @Test
    void addsTheDefaultSpecialties() {
        for (String name : SpecialtySeeder.DEFAULT_SPECIALTIES) {
            assertTrue(specialtyRepository.existsByName(name), "missing specialty: " + name);
        }
    }

    @Test
    void aSecondRunDoesNotDuplicate() {
        long before = specialtyRepository.count();

        specialtySeeder.run(null);

        assertEquals(before, specialtyRepository.count());
    }
}
