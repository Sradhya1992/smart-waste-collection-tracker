package com.smartwaste.pickup;

import jakarta.validation.Valid;
import jakarta.validation.constraints.FutureOrPresent;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;

@RestController
@RequestMapping("/api/pickups")
@CrossOrigin
public class PickupController {
    private final PickupRepository repository;

    public PickupController(PickupRepository repository) {
        this.repository = repository;
    }

    @GetMapping
    public List<PickupRequest> search(
            @RequestParam(name = "residentId", required = false) Long residentId,
            @RequestParam(name = "area", required = false) String area,
            @RequestParam(name = "status", required = false) PickupStatus status,
            @RequestParam(name = "date", required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate date
    ) {
        if (residentId != null) {
            return repository.findByResidentId(residentId);
        }
        if (area != null && !area.isBlank()) {
            return repository.findByAreaIgnoreCase(area);
        }
        if (status != null) {
            return repository.findByStatus(status);
        }
        if (date != null) {
            return repository.findByScheduledDate(date);
        }
        return repository.findAll();
    }

    @GetMapping("/{id}")
    public PickupRequest byId(@PathVariable("id") Long id) {
        return repository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Pickup request not found"));
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public PickupRequest schedule(@Valid @RequestBody SchedulePickupRequest request) {
        PickupRequest pickup = new PickupRequest();
        pickup.setResidentId(request.residentId());
        pickup.setResidentName(request.residentName());
        pickup.setAddress(request.address());
        pickup.setArea(request.area());
        pickup.setWasteType(request.wasteType());
        pickup.setScheduledDate(request.scheduledDate());
        pickup.setTimeSlot(request.timeSlot());
        pickup.setEstimatedWeightKg(request.estimatedWeightKg());
        pickup.setNotes(request.notes());
        pickup.setStatus(PickupStatus.SCHEDULED);
        pickup.setCreatedAt(LocalDateTime.now());
        pickup.setUpdatedAt(LocalDateTime.now());
        return repository.save(pickup);
    }

    @PutMapping("/{id}/assign")
    public PickupRequest assign(@PathVariable("id") Long id, @Valid @RequestBody AssignRouteRequest request) {
        PickupRequest pickup = byId(id);
        pickup.setAssignedRoute(request.assignedRoute());
        pickup.setAssignedCollector(request.assignedCollector());
        pickup.setStatus(PickupStatus.ASSIGNED);
        pickup.setUpdatedAt(LocalDateTime.now());
        return repository.save(pickup);
    }

    @PutMapping("/{id}/status")
    public PickupRequest updateStatus(@PathVariable("id") Long id, @Valid @RequestBody StatusUpdateRequest request) {
        PickupRequest pickup = byId(id);
        if ((request.status() == PickupStatus.IN_PROGRESS || request.status() == PickupStatus.COLLECTED)
                && (pickup.getAssignedRoute() == null || pickup.getAssignedRoute().isBlank())) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Pickup must be assigned before collection can start");
        }
        pickup.setStatus(request.status());
        pickup.setNotes(request.notes());
        pickup.setUpdatedAt(LocalDateTime.now());
        return repository.save(pickup);
    }

    public record SchedulePickupRequest(
            @NotNull Long residentId,
            @NotBlank String residentName,
            @NotBlank String address,
            @NotBlank String area,
            @NotNull WasteType wasteType,
            @FutureOrPresent LocalDate scheduledDate,
            @NotBlank String timeSlot,
            @Min(1) Integer estimatedWeightKg,
            String notes
    ) {
    }

    public record AssignRouteRequest(@NotBlank String assignedRoute, @NotBlank String assignedCollector) {
    }

    public record StatusUpdateRequest(@NotNull PickupStatus status, String notes) {
    }
}
