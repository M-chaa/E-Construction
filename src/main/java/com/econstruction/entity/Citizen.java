package com.econstruction.entity;

import com.econstruction.enums.Municipality;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.OneToMany;
import jakarta.persistence.Table;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Past;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.Builder;
import lombok.experimental.SuperBuilder;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

@Getter
@Setter
@SuperBuilder
@NoArgsConstructor
@Entity
@Table(name = "citizens")
public class Citizen extends User {

    @NotBlank
    @Column(name = "cin", nullable = false, unique = true)
    private String cin;

    @NotBlank
    @Column(name = "address", nullable = false)
    private String address;

    @Past
    @Column(name = "birth_date")
    private LocalDate birthDate;

    @NotNull
    @Enumerated(EnumType.STRING)
    @Column(name = "municipality", nullable = false)
    private Municipality municipality;

    @Builder.Default
    @OneToMany(mappedBy = "citizen")
    private List<BuildingPermitApplication> applications = new ArrayList<>();
}
