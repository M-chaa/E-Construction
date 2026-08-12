package com.econstruction.repository;

import com.econstruction.entity.ApplicationHistory;
import com.econstruction.entity.BuildingPermitApplication;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface ApplicationHistoryRepository extends JpaRepository<ApplicationHistory, Long> {

    List<ApplicationHistory> findByApplicationOrderByCreatedAtAsc(BuildingPermitApplication application);
}
