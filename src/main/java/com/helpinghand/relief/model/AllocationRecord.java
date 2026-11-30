package com.helpinghand.relief.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Table;

@Entity
@Table(name = "allocation_records")
public class AllocationRecord extends BaseAuditableEntity {

    private Long disasterId;

    private Long requestId;

    private Long resourceId;

    @Column(nullable = false, length = 120)
    private String resourceName;

    @Column(nullable = false, length = 150)
    private String location;

    @Column(nullable = false)
    private int victimsCount;

    @Column(nullable = false)
    private int requestedUnits;

    @Column(nullable = false)
    private int allocatedUnits;

    @Column(nullable = false)
    private int unitsPerVictim;

    @Column(nullable = false)
    private int remainderUnits;

    @Column(nullable = false, length = 60)
    private String strategy;

    @Column(nullable = false)
    private boolean reverted = false;

    public AllocationRecord() {
    }

    public Long getDisasterId() {
        return disasterId;
    }

    public void setDisasterId(Long disasterId) {
        this.disasterId = disasterId;
    }

    public Long getRequestId() {
        return requestId;
    }

    public void setRequestId(Long requestId) {
        this.requestId = requestId;
    }

    public Long getResourceId() {
        return resourceId;
    }

    public void setResourceId(Long resourceId) {
        this.resourceId = resourceId;
    }

    public String getResourceName() {
        return resourceName;
    }

    public void setResourceName(String resourceName) {
        this.resourceName = resourceName;
    }

    public String getLocation() {
        return location;
    }

    public void setLocation(String location) {
        this.location = location;
    }

    public int getVictimsCount() {
        return victimsCount;
    }

    public void setVictimsCount(int victimsCount) {
        this.victimsCount = victimsCount;
    }

    public int getRequestedUnits() {
        return requestedUnits;
    }

    public void setRequestedUnits(int requestedUnits) {
        this.requestedUnits = requestedUnits;
    }

    public int getAllocatedUnits() {
        return allocatedUnits;
    }

    public void setAllocatedUnits(int allocatedUnits) {
        this.allocatedUnits = allocatedUnits;
    }

    public int getUnitsPerVictim() {
        return unitsPerVictim;
    }

    public void setUnitsPerVictim(int unitsPerVictim) {
        this.unitsPerVictim = unitsPerVictim;
    }

    public int getRemainderUnits() {
        return remainderUnits;
    }

    public void setRemainderUnits(int remainderUnits) {
        this.remainderUnits = remainderUnits;
    }

    public String getStrategy() {
        return strategy;
    }

    public void setStrategy(String strategy) {
        this.strategy = strategy;
    }

    public boolean isReverted() {
        return reverted;
    }

    public void setReverted(boolean reverted) {
        this.reverted = reverted;
    }
}
