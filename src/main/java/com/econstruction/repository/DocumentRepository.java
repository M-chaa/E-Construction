package com.econstruction.repository;

import com.econstruction.entity.BuildingPermitApplication;
import com.econstruction.entity.Document;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface DocumentRepository extends JpaRepository<Document, Long> {

    List<Document> findByApplication(BuildingPermitApplication application);
}
