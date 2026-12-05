package cl.duoc.vidasalud.bff.controller;

import jakarta.servlet.http.HttpServletRequest;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.client.HttpStatusCodeException;
import org.springframework.web.client.RestTemplate;

import java.net.URI;

/**
 * Expone al frontend, detras del mismo JWT, los microservicios de analitica y de administracion.
 * Los permisos por rol se definen en SecurityConfig (analytics: Admin/Operador, admin: Admin).
 */
@RestController
@RequestMapping("/api")
public class GatewayController {

    private static final String ANALYTICS_PREFIX = "/api/analytics";
    private static final String KAFKA_PREFIX = "/api/admin/kafka";
    private static final String RABBIT_PREFIX = "/api/admin/rabbit";

    private final RestTemplate restTemplate;

    @Value("${analytics.service.url}")
    private String analyticsUrl;

    @Value("${kafka-admin.service.url}")
    private String kafkaAdminUrl;

    @Value("${rabbitmq-admin.service.url}")
    private String rabbitAdminUrl;

    public GatewayController(RestTemplate restTemplate) {
        this.restTemplate = restTemplate;
    }

    @RequestMapping("/analytics/**")
    public ResponseEntity<String> analytics(HttpServletRequest request,
                                            @RequestBody(required = false) String body) {
        return forward(request, body, analyticsUrl, ANALYTICS_PREFIX, "/api/analytics");
    }

    @RequestMapping("/admin/kafka/**")
    public ResponseEntity<String> kafkaAdmin(HttpServletRequest request,
                                             @RequestBody(required = false) String body) {
        return forward(request, body, kafkaAdminUrl, KAFKA_PREFIX, "/api/kafka");
    }

    @RequestMapping("/admin/rabbit/**")
    public ResponseEntity<String> rabbitAdmin(HttpServletRequest request,
                                              @RequestBody(required = false) String body) {
        return forward(request, body, rabbitAdminUrl, RABBIT_PREFIX, "/api");
    }

    private ResponseEntity<String> forward(HttpServletRequest request, String body,
                                           String baseUrl, String incomingPrefix, String targetPrefix) {
        String rest = request.getRequestURI().substring(incomingPrefix.length());
        String query = request.getQueryString();
        URI uri = URI.create(baseUrl + targetPrefix + rest + (query != null ? "?" + query : ""));

        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);
        try {
            ResponseEntity<String> response = restTemplate.exchange(
                    uri, HttpMethod.valueOf(request.getMethod()), new HttpEntity<>(body, headers), String.class);
            return ResponseEntity.status(response.getStatusCode())
                    .contentType(MediaType.APPLICATION_JSON)
                    .body(response.getBody());
        } catch (HttpStatusCodeException e) {
            return ResponseEntity.status(e.getStatusCode())
                    .contentType(MediaType.APPLICATION_JSON)
                    .body(e.getResponseBodyAsString());
        }
    }
}
