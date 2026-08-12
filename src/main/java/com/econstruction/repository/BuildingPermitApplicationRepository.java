package com.econstruction.repository;

import com.econstruction.entity.Citizen;
import com.econstruction.entity.BuildingPermitApplication;
import com.econstruction.enums.ApplicationStatus;
import jakarta.persistence.LockModeType;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.Collection;
import java.util.Optional;

public interface BuildingPermitApplicationRepository extends JpaRepository<BuildingPermitApplication, Long>, JpaSpecificationExecutor<BuildingPermitApplication> {

    @EntityGraph(attributePaths = {"citizen", "documents", "reports"})
    Page<BuildingPermitApplication> findByCitizen(Citizen citizen, Pageable pageable);

    Page<BuildingPermitApplication> findByCitizenOrderByCreatedAtDescIdDesc(Citizen citizen, Pageable pageable);

    @EntityGraph(attributePaths = {"citizen", "documents", "reports"})
    Page<BuildingPermitApplication> findByStatus(ApplicationStatus status, Pageable pageable);

    @EntityGraph(attributePaths = {"citizen", "documents", "reports"})
    Page<BuildingPermitApplication> findByStatusIn(Collection<ApplicationStatus> statuses, Pageable pageable);

    @Query("""
            select distinct application
            from BuildingPermitApplication application
            left join fetch application.citizen
            left join fetch application.documents
            left join fetch application.reports
            where application.id = :id
            """)
    Optional<BuildingPermitApplication> findWithDetailsById(@Param("id") Long id);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("""
            select application
            from BuildingPermitApplication application
            left join fetch application.citizen
            left join fetch application.reports
            where application.id = :id
            """)
    Optional<BuildingPermitApplication> findWithReportByIdForUpdate(@Param("id") Long id);
}
