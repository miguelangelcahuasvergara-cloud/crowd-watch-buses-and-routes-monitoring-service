package com.crowdwatch.barm.domain.models.entities;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Lob;
import jakarta.persistence.PrePersist;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import org.apache.commons.lang3.RandomStringUtils;
import org.hibernate.annotations.Cache;
import org.hibernate.annotations.CacheConcurrencyStrategy;

import com.fasterxml.jackson.annotation.JsonIgnore;

import static java.util.Objects.isNull;

@Entity
@Table(name = "routes")
@AllArgsConstructor
@NoArgsConstructor
@Data
@Builder
@Cache(usage = CacheConcurrencyStrategy.NONSTRICT_READ_WRITE)
public class Route {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(nullable = false)
    @JsonIgnore
    private Long id;

    @Column(name = "code", nullable = false, unique = true, length = 12)
    private String code;

    @Column(name = "name", nullable = false, unique = true)
    private String name;

    @Lob
    @Column(name = "description", nullable = false)
    private String description;

    @Column(name = "organization_code", nullable = false)
    private String organizationCode;
    
    @Column(name = "center_control_operator_code")
    private String centerControlOperatorCode;

    @PrePersist
    public void generateCode() {
        if(!isNull(code)) {
            return;
        }
        code = RandomStringUtils.randomAlphanumeric(12);
    }

    public void updateRouteData(Route route) {
        name = route.name;
        description = route.description;
        centerControlOperatorCode = route.centerControlOperatorCode;
    }
}
