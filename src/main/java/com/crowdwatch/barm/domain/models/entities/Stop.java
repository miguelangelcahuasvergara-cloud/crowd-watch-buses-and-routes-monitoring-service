package com.crowdwatch.barm.domain.models.entities;

import org.apache.commons.lang3.RandomStringUtils;

import com.crowdwatch.barm.domain.models.value_objects.GPSLocation;

import jakarta.persistence.Column;
import jakarta.persistence.Embedded;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.PrePersist;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import static java.util.Objects.isNull;

@Entity
@Table(name = "stops")
@AllArgsConstructor
@NoArgsConstructor
@Data
@Builder
public class Stop {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "code", nullable = false, unique = true, length = 12)
    private String code;

    @Column(name = "name", nullable = false)
    private String name;

    @Embedded
    private GPSLocation location;

    @ManyToOne
    @JoinColumn(name = "assigned_route_id", referencedColumnName = "id")
    private Route assignedRoute;

    @Column(name = "position", nullable = false)
    private Integer position;

    @PrePersist
    public void generateCode() {
        if(!isNull(code)) {
            return;
        }
        code = RandomStringUtils.randomAlphanumeric(12);
    }
}
