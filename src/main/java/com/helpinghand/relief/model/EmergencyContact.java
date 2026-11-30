package com.helpinghand.relief.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Table;

@Entity
@Table(name = "emergency_contacts")
public class EmergencyContact extends BaseAuditableEntity {

    @Column(nullable = false, length = 120)
    private String title;

    @Column(nullable = false, length = 16)
    private String icon;

    @Column(nullable = false, length = 50)
    private String phoneNumber;

    @Column(nullable = false, length = 30)
    private String dialNumber;

    @Column(nullable = false)
    private boolean available;

    public EmergencyContact() {
    }

    public EmergencyContact(String title, String icon, String phoneNumber, String dialNumber, boolean available) {
        this.title = title;
        this.icon = icon;
        this.phoneNumber = phoneNumber;
        this.dialNumber = dialNumber;
        this.available = available;
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public String getIcon() {
        return icon;
    }

    public void setIcon(String icon) {
        this.icon = icon;
    }

    public String getPhoneNumber() {
        return phoneNumber;
    }

    public void setPhoneNumber(String phoneNumber) {
        this.phoneNumber = phoneNumber;
    }

    public String getDialNumber() {
        return dialNumber;
    }

    public void setDialNumber(String dialNumber) {
        this.dialNumber = dialNumber;
    }

    public boolean isAvailable() {
        return available;
    }

    public void setAvailable(boolean available) {
        this.available = available;
    }
}
