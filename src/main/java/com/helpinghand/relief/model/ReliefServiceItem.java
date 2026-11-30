package com.helpinghand.relief.model;

import com.helpinghand.relief.model.enums.ServiceStatus;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.Table;

@Entity
@Table(name = "relief_services")
public class ReliefServiceItem extends BaseAuditableEntity {

    @Column(nullable = false, unique = true, length = 120)
    private String name;

    @Column(nullable = false, length = 500)
    private String description;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private ServiceStatus status;

    @Column(nullable = false)
    private int baseRequestCount;

    public ReliefServiceItem() {
    }

    public ReliefServiceItem(String name, String description, ServiceStatus status, int baseRequestCount) {
        this.name = name;
        this.description = description;
        this.status = status;
        this.baseRequestCount = baseRequestCount;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public ServiceStatus getStatus() {
        return status;
    }

    public void setStatus(ServiceStatus status) {
        this.status = status;
    }

    public int getBaseRequestCount() {
        return baseRequestCount;
    }

    public void setBaseRequestCount(int baseRequestCount) {
        this.baseRequestCount = baseRequestCount;
    }
}
