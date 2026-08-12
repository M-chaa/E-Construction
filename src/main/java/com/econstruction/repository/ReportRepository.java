package com.econstruction.repository;

import com.econstruction.entity.Report;
import com.econstruction.enums.PreferredLanguage;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface ReportRepository extends JpaRepository<Report, Long> {

    Optional<Report> findByApplication_IdAndLanguage(Long applicationId, PreferredLanguage language);

    List<Report> findAllByApplication_IdOrderByLanguageAsc(Long applicationId);
}
