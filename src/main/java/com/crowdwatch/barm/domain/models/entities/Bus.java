package com.crowdwatch.barm.domain.models.entities;

import org.apache.commons.lang3.RandomStringUtils;

import com.crowdwatch.barm.domain.models.enums.BusStatus;
import com.fasterxml.jackson.annotation.JsonIgnore;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.OneToOne;
import jakarta.persistence.PrePersist;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import static java.util.Objects.isNull;

@Entity
@Table(name = "buses")
@AllArgsConstructor
@NoArgsConstructor
@Data
@Builder
public class Bus {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @JsonIgnore
    private Long id;

    @Column(name = "code", nullable = false, unique = true, length = 12)
    private String code;

    @Column(name = "licence_plate", nullable = false, unique = true)
    private String licencePlate;

    @Column(name = "capacity", nullable = false)
    private Long capacity;

    @ManyToOne()
    @JoinColumn(name = "route_id", referencedColumnName = "id", nullable = true)
    private Route assignedRoute;

    @OneToOne(mappedBy = "assignedBus", fetch = FetchType.LAZY)
    private BusDriver assignedBusDriver;

    @Column(name = "status", nullable = false)
    private BusStatus status;

    @Column(name = "organization_code", nullable = false)
    private String organizationCode;

    @PrePersist
    public void generateCode() {
        if(!isNull(code)) {
            return;
        }
        code = RandomStringUtils.randomAlphanumeric(12);
    }

    public void updateBusData(Bus bus) {
        licencePlate = bus.licencePlate;
        capacity = bus.capacity;
        status = bus.status;
    }
}
