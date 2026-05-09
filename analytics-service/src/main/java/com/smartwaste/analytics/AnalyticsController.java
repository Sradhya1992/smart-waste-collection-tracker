package com.smartwaste.analytics;

import java.util.List;
import java.util.Map;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.http.HttpMethod;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.client.RestTemplate;

@RestController
@RequestMapping("/api/analytics")
@CrossOrigin
public class AnalyticsController {
    private final RestTemplate restTemplate;
    private final String pickupServiceUrl;

    public AnalyticsController(RestTemplate restTemplate, @Value("${services.pickup-url}") String pickupServiceUrl) {
        this.restTemplate = restTemplate;
        this.pickupServiceUrl = pickupServiceUrl;
    }

    @GetMapping("/summary")
    public AnalyticsSummary summary() {
        List<Map<String, Object>> pickups = fetchPickups();
        long total = pickups.size();
        long collected = countBy(pickups, "status", "COLLECTED");
        long missed = countBy(pickups, "status", "MISSED");
        long recyclable = countBy(pickups, "wasteType", "RECYCLABLE") + countBy(pickups, "wasteType", "E_WASTE");
        long general = countBy(pickups, "wasteType", "GENERAL");
        long organic = countBy(pickups, "wasteType", "ORGANIC");
        int estimatedWeight = pickups.stream()
                .mapToInt(row -> ((Number) row.getOrDefault("estimatedWeightKg", 0)).intValue())
                .sum();
        return new AnalyticsSummary(total, collected, missed, recyclable, general, organic, estimatedWeight);
    }

    @GetMapping("/area")
    public Map<String, Long> areaWisePickups() {
        List<Map<String, Object>> pickups = fetchPickups();
        return pickups.stream().collect(java.util.stream.Collectors.groupingBy(
                row -> String.valueOf(row.getOrDefault("area", "Unknown")),
                java.util.stream.Collectors.counting()
        ));
    }

    private List<Map<String, Object>> fetchPickups() {
        ResponseEntity<List<Map<String, Object>>> response = restTemplate.exchange(
                pickupServiceUrl + "/api/pickups",
                HttpMethod.GET,
                null,
                new ParameterizedTypeReference<>() {
                }
        );
        return response.getBody() == null ? List.of() : response.getBody();
    }

    private long countBy(List<Map<String, Object>> rows, String key, String value) {
        return rows.stream().filter(row -> value.equals(String.valueOf(row.get(key)))).count();
    }

    public record AnalyticsSummary(
            long totalPickups,
            long collectedPickups,
            long missedPickups,
            long recyclablePickups,
            long generalPickups,
            long organicPickups,
            int estimatedWeightKg
    ) {
    }
}
