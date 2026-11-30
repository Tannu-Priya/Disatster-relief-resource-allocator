package com.helpinghand.relief.model;

import com.helpinghand.relief.model.enums.DisasterStatus;
import com.helpinghand.relief.model.enums.DisasterType;
import com.helpinghand.relief.model.enums.SeverityLevel;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.Table;

@Entity
@Table(name = "disasters")
public class Disaster extends BaseAuditableEntity {

    @Column(nullable = false, length = 150)
    private String name;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 30)
    private DisasterType disasterType;

    @Column(nullable = false, length = 150)
    private String location;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private SeverityLevel severity;

    @Column(nullable = false)
    private int affectedPopulation;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private DisasterStatus status = DisasterStatus.ACTIVE;

    private Double latitude;

    private Double longitude;

    @Column(length = 500)
    private String description;

    public Disaster() {
    }

    public Disaster(String name, DisasterType disasterType, String location,
                    SeverityLevel severity, int affectedPopulation,
                    Double latitude, Double longitude, String description) {
        this.name = name;
        this.disasterType = disasterType;
        this.location = location;
        this.severity = severity;
        this.affectedPopulation = affectedPopulation;
        this.status = DisasterStatus.ACTIVE;
        this.latitude = latitude;
        this.longitude = longitude;
        this.description = description;
    }

    /**
     * Computes an urgency score used by priority-based scheduling and greedy dispatch.
     */
    public int calculateUrgencyScore() {
        int severityWeight = severity != null ? severity.getWeight() : 1;
        int populationFactor = Math.max(1, affectedPopulation / 100);
        return severityWeight * 100 + Math.min(populationFactor, 200);
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public DisasterType getDisasterType() {
        return disasterType;
    }

    public void setDisasterType(DisasterType disasterType) {
        this.disasterType = disasterType;
    }

    public String getLocation() {
        return location;
    }

    public void setLocation(String location) {
        this.location = location;
    }

    public SeverityLevel getSeverity() {
        return severity;
    }

    public void setSeverity(SeverityLevel severity) {
        this.severity = severity;
    }

    public int getAffectedPopulation() {
        return affectedPopulation;
    }

    public void setAffectedPopulation(int affectedPopulation) {
        this.affectedPopulation = affectedPopulation;
    }

    public DisasterStatus getStatus() {
        return status;
    }

    public void setStatus(DisasterStatus status) {
        this.status = status;
    }

    public Double getLatitude() {
        return latitude;
    }

    public void setLatitude(Double latitude) {
        this.latitude = latitude;
    }

    public Double getLongitude() {
        return longitude;
    }

    public void setLongitude(Double longitude) {
        this.longitude = longitude;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }
}
