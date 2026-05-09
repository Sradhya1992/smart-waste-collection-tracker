package com.smartwaste.gateway;

import jakarta.servlet.http.HttpServletRequest;
import java.net.URI;
import java.util.Map;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.client.RestTemplate;
import org.springframework.web.util.UriComponentsBuilder;

@RestController
@CrossOrigin
public class GatewayController {
    private final RestTemplate restTemplate;
    private final Map<String, String> serviceUrls;

    public GatewayController(
            RestTemplate restTemplate,
            @Value("${services.user-url}") String userUrl,
            @Value("${services.pickup-url}") String pickupUrl,
            @Value("${services.notification-url}") String notificationUrl,
            @Value("${services.analytics-url}") String analyticsUrl
    ) {
        this.restTemplate = restTemplate;
        this.serviceUrls = Map.of(
                "/api/users", userUrl,
                "/api/pickups", pickupUrl,
                "/api/notifications", notificationUrl,
                "/api/analytics", analyticsUrl
        );
    }

    @RequestMapping("/api/**")
    public ResponseEntity<String> route(HttpServletRequest request, @RequestBody(required = false) String body) {
        String path = request.getRequestURI();
        String targetBase = serviceUrls.entrySet().stream()
                .filter(entry -> path.startsWith(entry.getKey()))
                .map(Map.Entry::getValue)
                .findFirst()
                .orElseThrow(() -> new IllegalArgumentException("No route configured for " + path));

        URI target = UriComponentsBuilder.fromHttpUrl(targetBase)
                .path(path)
                .query(request.getQueryString())
                .build(true)
                .toUri();

        HttpHeaders headers = new HttpHeaders();
        String contentType = request.getHeader(HttpHeaders.CONTENT_TYPE);
        if (contentType != null) {
            headers.add(HttpHeaders.CONTENT_TYPE, contentType);
        }
        String authorization = request.getHeader(HttpHeaders.AUTHORIZATION);
        if (authorization != null) {
            headers.add(HttpHeaders.AUTHORIZATION, authorization);
        }

        return restTemplate.exchange(target, HttpMethod.valueOf(request.getMethod()), new HttpEntity<>(body, headers), String.class);
    }
}
