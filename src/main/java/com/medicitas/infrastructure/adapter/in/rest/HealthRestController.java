package com.medicitas.infrastructure.adapter.in.rest;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;
import java.util.Map;

@RestController
public class HealthRestController {
    @GetMapping("/api/health") public Map<String,String> health() { return Map.of("servicio","medicitas","estado","disponible"); }
}
