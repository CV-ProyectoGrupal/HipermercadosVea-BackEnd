package com.plaza_vea.plaza.vea.transversal.salud;

import java.time.Instant;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/** Salud del servicio. Publico, sin autenticacion. */
@RestController
@RequestMapping("/api/salud")
public class SaludController {

    @GetMapping
    public SaludResponse salud() {
        return new SaludResponse("OK", Instant.now());
    }

    public record SaludResponse(String estado, Instant fecha) {
    }
}
