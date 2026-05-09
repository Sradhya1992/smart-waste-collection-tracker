package com.smartwaste.pickup;

import java.time.LocalDate;
import java.time.LocalDateTime;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class DataLoader {
    @Bean
    CommandLineRunner seedPickups(PickupRepository repository) {
        return args -> {
            if (repository.count() > 0) {
                return;
            }
            repository.save(pickup(1L, "Riya Sharma", "Green Park", WasteType.RECYCLABLE, PickupStatus.COLLECTED, 9));
            repository.save(pickup(1L, "Riya Sharma", "Green Park", WasteType.ORGANIC, PickupStatus.SCHEDULED, 5));
            repository.save(pickup(4L, "Karan Mehta", "Lake View", WasteType.GENERAL, PickupStatus.MISSED, 11));
            repository.save(pickup(5L, "Nisha Rao", "Tech Colony", WasteType.E_WASTE, PickupStatus.ASSIGNED, 3));
        };
    }

    private PickupRequest pickup(Long residentId, String residentName, String area, WasteType type, PickupStatus status, int weight) {
        PickupRequest pickup = new PickupRequest();
        pickup.setResidentId(residentId);
        pickup.setResidentName(residentName);
        pickup.setAddress("House 24, " + area);
        pickup.setArea(area);
        pickup.setWasteType(type);
        pickup.setStatus(status);
        pickup.setScheduledDate(LocalDate.now().plusDays(status == PickupStatus.COLLECTED ? -1 : 1));
        pickup.setTimeSlot("08:00-10:00");
        pickup.setAssignedRoute(area + " Morning Route");
        pickup.setAssignedCollector("Amit Collector");
        pickup.setEstimatedWeightKg(weight);
        pickup.setNotes("Seed data for demo workflow");
        pickup.setCreatedAt(LocalDateTime.now().minusDays(1));
        pickup.setUpdatedAt(LocalDateTime.now());
        return pickup;
    }
}
