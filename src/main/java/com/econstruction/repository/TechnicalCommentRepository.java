package com.econstruction.repository;

import com.econstruction.entity.BuildingPermitApplication;
import com.econstruction.entity.TechnicalComment;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface TechnicalCommentRepository extends JpaRepository<TechnicalComment, Long> {

    List<TechnicalComment> findByApplicationOrderByCreatedAtAsc(BuildingPermitApplication application);
}
