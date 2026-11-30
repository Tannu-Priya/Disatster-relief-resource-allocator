package com.helpinghand.relief.controller;

import com.helpinghand.relief.model.EmergencyContact;
import com.helpinghand.relief.service.ReliefServiceManager;
import java.util.List;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/emergency-contacts")
public class EmergencyContactController {

    private final ReliefServiceManager serviceManager;

    public EmergencyContactController(ReliefServiceManager serviceManager) {
        this.serviceManager = serviceManager;
    }

    @GetMapping
    public List<EmergencyContact> getEmergencyContacts() {
        return serviceManager.getAllEmergencyContacts();
    }
}
