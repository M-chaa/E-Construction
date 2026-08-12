package com.econstruction.repository;

import com.econstruction.entity.BuildingPermitApplication;
import com.econstruction.entity.Citizen;
import com.econstruction.enums.ApplicationStatus;
import com.econstruction.enums.Municipality;
import com.econstruction.enums.UserRole;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.test.context.TestPropertySource;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

import static org.assertj.core.api.Assertions.assertThat;

@DataJpaTest
@TestPropertySource(properties = {
        "spring.jpa.hibernate.ddl-auto=create-drop",
        "spring.flyway.enabled=false",
        "spring.jpa.show-sql=true",
        "spring.jpa.properties.hibernate.format_sql=true"
})
class BuildingPermitApplicationRepositoryTest {

    @Autowired
    private BuildingPermitApplicationRepository applicationRepository;

    @Autowired
    private CitizenRepository citizenRepository;

    @Test
    void findByCitizenOrderByCreatedAtDescIdDescReturnsLatestApplicationsFirst() {
        Citizen citizen = citizenRepository.save(citizen("citizen@example.com", "CIN-001"));
        LocalDateTime baseDate = LocalDateTime.of(2026, 7, 9, 8, 0);

        for (int index = 0; index < 10; index++) {
            applicationRepository.save(application(citizen, "old-" + index, baseDate.plusHours(index), "REF-OLD-" + index));
        }

        LocalDateTime newestDate = LocalDateTime.of(2026, 7, 24, 13, 30);
        applicationRepository.save(application(citizen, "same-created-at-lower-id", newestDate, "REF-SAME-1"));
        BuildingPermitApplication newest = applicationRepository.save(application(citizen, "vvv", newestDate, "REF-SAME-2"));

        Page<BuildingPermitApplication> page = applicationRepository.findByCitizenOrderByCreatedAtDescIdDesc(
                citizen,
                PageRequest.of(0, 10)
        );

        assertThat(page.getContent()).hasSize(10);
        assertThat(page.getContent().get(0).getProjectDescription()).isEqualTo("vvv");
        assertThat(page.getContent().get(0).getId()).isEqualTo(newest.getId());
        assertThat(page.getContent().get(1).getProjectDescription()).isEqualTo("same-created-at-lower-id");
        assertThat(page.getContent().get(9).getProjectDescription()).isEqualTo("old-2");
        assertThat(page.getContent())
                .isSortedAccordingTo((left, right) -> {
                    int byCreatedAt = right.getCreatedAt().compareTo(left.getCreatedAt());
                    if (byCreatedAt != 0) {
                        return byCreatedAt;
                    }
                    return right.getId().compareTo(left.getId());
                });
    }

    private Citizen citizen(String email, String cin) {
        return Citizen.builder()
                .firstName("Test")
                .lastName("Citizen")
                .email(email)
                .password("encoded-password")
                .phone("20000000")
                .role(UserRole.CITIZEN)
                .createdAt(LocalDateTime.now())
                .cin(cin)
                .address("Tunis")
                .birthDate(LocalDate.of(1990, 1, 1))
                .municipality(Municipality.TUNIS)
                .build();
    }

    private BuildingPermitApplication application(Citizen citizen, String description, LocalDateTime createdAt, String reference) {
        BuildingPermitApplication application = new BuildingPermitApplication();
        application.setCitizen(citizen);
        application.setReference(reference);
        application.setCreatedAt(createdAt);
        application.setUpdatedAt(createdAt);
        application.setStatus(ApplicationStatus.SUBMITTED);
        application.setProjectDescription(description);
        application.setLandAddress("Adresse test");
        application.setLandArea(BigDecimal.TEN);
        application.setWorkType("Construction nouvelle");
        return application;
    }
}
