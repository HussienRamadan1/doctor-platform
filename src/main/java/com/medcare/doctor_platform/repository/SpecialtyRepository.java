package com.medcare.doctor_platform.repository;

import com.medcare.doctor_platform.entity.Specialty;
import org.springframework.data.jpa.repository.JpaRepository;

public interface SpecialtyRepository extends JpaRepository<Specialty, Long> {

    boolean existsByName(String name);
}
