package com.helpinghand.relief.config;

import com.helpinghand.relief.model.Disaster;
import com.helpinghand.relief.model.EmergencyContact;
import com.helpinghand.relief.model.ReliefServiceItem;
import com.helpinghand.relief.model.ReliefUser;
import com.helpinghand.relief.model.ResourceItem;
import com.helpinghand.relief.model.enums.DisasterType;
import com.helpinghand.relief.model.enums.ResourceCategory;
import com.helpinghand.relief.model.enums.ServiceStatus;
import com.helpinghand.relief.model.enums.SeverityLevel;
import com.helpinghand.relief.repository.DisasterRepository;
import com.helpinghand.relief.repository.EmergencyContactRepository;
import com.helpinghand.relief.repository.ReliefServiceItemRepository;
import com.helpinghand.relief.repository.ReliefUserRepository;
import com.helpinghand.relief.repository.ResourceItemRepository;
import com.helpinghand.relief.service.AuthService;
import com.helpinghand.relief.service.DisasterService;
import com.helpinghand.relief.service.ResourceInventoryService;
import java.util.List;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

@Component
public class DataInitializer implements CommandLineRunner {

    private final ResourceItemRepository resourceRepository;
    private final DisasterRepository disasterRepository;
    private final ReliefServiceItemRepository serviceRepository;
    private final EmergencyContactRepository contactRepository;
    private final ReliefUserRepository userRepository;
    private final ResourceInventoryService inventoryService;
    private final DisasterService disasterService;

    public DataInitializer(
            ResourceItemRepository resourceRepository,
            DisasterRepository disasterRepository,
            ReliefServiceItemRepository serviceRepository,
            EmergencyContactRepository contactRepository,
            ReliefUserRepository userRepository,
            ResourceInventoryService inventoryService,
            DisasterService disasterService) {
        this.resourceRepository = resourceRepository;
        this.disasterRepository = disasterRepository;
        this.serviceRepository = serviceRepository;
        this.contactRepository = contactRepository;
        this.userRepository = userRepository;
        this.inventoryService = inventoryService;
        this.disasterService = disasterService;
    }

    @Override
    public void run(String... args) {
        seedResources();
        seedDisasters();
        seedServices();
        seedEmergencyContacts();
        seedDefaultUser();
        inventoryService.refreshIndex();
        disasterService.warmCache();
    }

    private void seedResources() {
        if (resourceRepository.count() > 0) {
            return;
        }
        resourceRepository.saveAll(List.of(
            new ResourceItem(
                "Emergency Shelter",
                ResourceCategory.SHELTER,
                "Temporary shelters for displaced families and individuals needing safe accommodations.",
                200,
                150,
                "tents",
                4,
                "Delhi"
            ),
            new ResourceItem(
                "Baby & Medical Needs",
                ResourceCategory.MEDICAL,
                "Essential infant care items and medical kits for emergencies.",
                200,
                90,
                "kits",
                5,
                "Chennai"
            ),
            new ResourceItem(
                "Water Supply",
                ResourceCategory.WATER,
                "Clean drinking water for distribution in affected zones.",
                200,
                120,
                "liters",
                5,
                "Mumbai"
            ),
            new ResourceItem(
                "Food Distribution",
                ResourceCategory.FOOD,
                "Nutritious food packets available for daily meal support.",
                200,
                180,
                "packets",
                4,
                "Kolkata"
            )
        ));
    }

    private void seedDisasters() {
        if (disasterRepository.count() > 0) {
            return;
        }
        disasterRepository.saveAll(List.of(
            new Disaster(
                "Coastal Cyclone Alert",
                DisasterType.CYCLONE,
                "Chennai",
                SeverityLevel.CRITICAL,
                4500,
                13.0827,
                80.2707,
                "Severe cyclone surge requiring immediate medical kits and water supply."
            ),
            new Disaster(
                "Monsoon Urban Flooding",
                DisasterType.FLOOD,
                "Mumbai",
                SeverityLevel.HIGH,
                3200,
                19.0760,
                72.8777,
                "Heavy rainfall causing low-lying waterlogging and shelter displacement."
            ),
            new Disaster(
                "Yamuna Basin Flood Watch",
                DisasterType.FLOOD,
                "Delhi",
                SeverityLevel.MEDIUM,
                1800,
                28.6139,
                77.2090,
                "Rising river levels near relief camps; food and shelter standby."
            )
        ));
    }

    private void seedServices() {
        if (serviceRepository.count() > 0) {
            return;
        }
        serviceRepository.saveAll(List.of(
            new ReliefServiceItem(
                "🌊 Flood Report Assistance",
                "Access flood monitoring updates, evacuation support, and post-flood rehabilitation resources.",
                ServiceStatus.ACTIVE,
                54
            ),
            new ReliefServiceItem(
                "🔥 Fire Rescue",
                "Emergency fire services, safety tips, and firefighting station info.",
                ServiceStatus.ACTIVE,
                39
            ),
            new ReliefServiceItem(
                "🦓 Wildlife Protection",
                "Manage wildlife emergencies and human-animal conflict safely and swiftly.",
                ServiceStatus.INACTIVE,
                24
            ),
            new ReliefServiceItem(
                "⚠️ Hazard Alert",
                "Receive timely alerts for chemical, environmental, and structural hazards.",
                ServiceStatus.ACTIVE,
                0
            )
        ));
    }

    private void seedEmergencyContacts() {
        if (contactRepository.count() > 0) {
            return;
        }
        contactRepository.saveAll(List.of(
            new EmergencyContact("Police", "🚓", "100", "100", true),
            new EmergencyContact("Ambulance", "🚑", "102 / 108", "102", true),
            new EmergencyContact("Fire Brigade", "🚒", "101", "101", false),
            new EmergencyContact("Disaster Management", "🆘", "1078", "1078", true),
            new EmergencyContact("Child Helpline", "👶", "1098", "1098", true),
            new EmergencyContact("Senior Citizen Helpline", "👵", "14567", "14567", false),
            new EmergencyContact("Women’s Helpline", "👩", "1091", "1091", true),
            new EmergencyContact("Mental Health Support", "🧠", "9152987821", "9152987821", true)
        ));
    }

    private void seedDefaultUser() {
        String defaultEmail = "disasterrelief@gmail.com";
        if (userRepository.existsByEmailIgnoreCase(defaultEmail)) {
            return;
        }
        userRepository.save(new ReliefUser(
            "Piyush",
            "Kumar",
            defaultEmail,
            AuthService.hashPassword("7391@Piyush12")
        ));
    }
}
