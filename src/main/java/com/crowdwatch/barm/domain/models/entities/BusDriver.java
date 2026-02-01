package com.crowdwatch.barm.domain.models.entities;

import org.apache.commons.lang3.RandomStringUtils;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.OneToOne;
import jakarta.persistence.PrePersist;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import static java.util.Objects.isNull;
import static java.util.Objects.nonNull;

@Entity
@Table(name = "drivers")
@AllArgsConstructor
@NoArgsConstructor
@Data
@Builder
public class BusDriver {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "code", nullable = false, unique = true, length = 12)
    private String code;

    @Column(name = "first_name", nullable = false)
    private String firstName;

    @Column(name = "last_name", nullable = false)
    private String lastName;

    @Column(name = "licence_number", unique = true)
    private String licenseNumber;

    @OneToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "assigned_bus_id", referencedColumnName = "id", nullable = true, unique = true)
    private Bus assignedBus;

    @Column(name = "organization_code", nullable = false)
    private String organizationCode;

    private transient String password;

    @PrePersist
    public void generateCode() {
        if(!isNull(code)) {
            return;
        }
        code = RandomStringUtils.randomAlphanumeric(12);
    }
    public void updateBusDriverData(BusDriver busDriver) {
        firstName = busDriver.firstName;
        lastName = busDriver.lastName;
        if(nonNull(busDriver.licenseNumber)) {
            licenseNumber = busDriver.licenseNumber;
        }
    }
}
