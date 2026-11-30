package com.helpinghand.relief.model;

import com.helpinghand.relief.exception.InsufficientResourceException;
import com.helpinghand.relief.exception.InvalidOperationException;
import com.helpinghand.relief.model.enums.ResourceCategory;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.Table;

@Entity
@Table(name = "resource_items")
public class ResourceItem extends BaseAuditableEntity {

    @Column(nullable = false, unique = true, length = 120)
    private String name;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 30)
    private ResourceCategory category;

    @Column(nullable = false, length = 500)
    private String description;

    @Column(nullable = false)
    private int totalCapacity;

    @Column(nullable = false)
    private int availableQuantity;

    @Column(nullable = false, length = 40)
    private String unit;

    @Column(nullable = false)
    private int priorityWeight;

    @Column(nullable = false, length = 100)
    private String locationHub;

    public ResourceItem() {
    }

    public ResourceItem(String name, ResourceCategory category, String description,
                        int totalCapacity, int availableQuantity, String unit,
                        int priorityWeight, String locationHub) {
        this.name = name;
        this.category = category;
        this.description = description;
        this.totalCapacity = totalCapacity;
        this.availableQuantity = availableQuantity;
        this.unit = unit;
        this.priorityWeight = priorityWeight;
        this.locationHub = locationHub;
    }

    public void allocate(int quantity) {
        if (quantity <= 0) {
            throw new InvalidOperationException("Allocation quantity must be greater than zero.");
        }
        if (quantity > availableQuantity) {
            throw new InsufficientResourceException(
                "Insufficient stock for '%s': requested %d, available %d"
                    .formatted(name, quantity, availableQuantity)
            );
        }
        this.availableQuantity -= quantity;
    }

    public void restock(int quantity) {
        if (quantity <= 0) {
            throw new InvalidOperationException("Restock quantity must be greater than zero.");
        }
        this.availableQuantity += quantity;
        if (this.availableQuantity > this.totalCapacity) {
            this.totalCapacity = this.availableQuantity;
        }
    }

    public int getAvailabilityPercentage() {
        if (totalCapacity <= 0) {
            return 0;
        }
        return (int) Math.round((availableQuantity * 100.0) / totalCapacity);
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public ResourceCategory getCategory() {
        return category;
    }

    public void setCategory(ResourceCategory category) {
        this.category = category;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public int getTotalCapacity() {
        return totalCapacity;
    }

    public void setTotalCapacity(int totalCapacity) {
        this.totalCapacity = totalCapacity;
    }

    public int getAvailableQuantity() {
        return availableQuantity;
    }

    public void setAvailableQuantity(int availableQuantity) {
        this.availableQuantity = availableQuantity;
    }

    public String getUnit() {
        return unit;
    }

    public void setUnit(String unit) {
        this.unit = unit;
    }

    public int getPriorityWeight() {
        return priorityWeight;
    }

    public void setPriorityWeight(int priorityWeight) {
        this.priorityWeight = priorityWeight;
    }

    public String getLocationHub() {
        return locationHub;
    }

    public void setLocationHub(String locationHub) {
        this.locationHub = locationHub;
    }
}
