package com.econstruction.repository;

import com.econstruction.entity.Citizen;
import org.springframework.data.jpa.repository.JpaRepository;


public interface CitizenRepository extends JpaRepository<Citizen, Long> {

    boolean existsByCin(String cin);
}
