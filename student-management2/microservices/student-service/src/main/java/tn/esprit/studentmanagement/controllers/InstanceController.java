package tn.esprit.studentmanagement.controllers;

import org.springframework.core.env.Environment;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/** Dit quelle instance repond : sert a prouver l'equilibrage de charge. */
@RestController
@RequestMapping("/api/students/instance")
public class InstanceController {

    public record InstanceInfo(String service, String port) {
    }

    private final Environment environment;

    public InstanceController(Environment environment) {
        this.environment = environment;
    }

    @GetMapping
    public InstanceInfo instance() {
        return new InstanceInfo("student-service", environment.getProperty("local.server.port"));
    }
}
