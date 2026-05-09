package com.smartwaste.pickup;

import java.time.LocalDate;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface PickupRepository extends JpaRepository<PickupRequest, Long> {
    List<PickupRequest> findByResidentId(Long residentId);

    List<PickupRequest> findByAreaIgnoreCase(String area);

    List<PickupRequest> findByScheduledDate(LocalDate scheduledDate);

    List<PickupRequest> findByStatus(PickupStatus status);
}
