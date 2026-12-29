package tn.esprit.studentmanagement.controllers;

import org.springframework.dao.DataAccessResourceFailureException;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;

/**
 * Provoque volontairement les pannes de l'enonce, pour montrer comment enrollment-service reagit.
 * Aucune donnee n'est modifiee.
 */
@RestController
@RequestMapping("/api/students/simulation")
public class SimulationController {

    private static final long LATENCY_MS = 7000; // plus que les 5 s acceptees par le client

    public record SimulatedStudent(Long idStudent, String firstName, String lastName, String email) {
    }

    private static final SimulatedStudent VALID =
            new SimulatedStudent(1L, "Amal", "Ben Salah", "amal@fst.tn");

    @GetMapping("/{type}")
    public SimulatedStudent simulate(@PathVariable String type,
                                     @RequestParam(defaultValue = "1") int attempt) throws InterruptedException {
        switch (type) {
            case "NORMAL":
                return VALID;
            case "FLAKY": // echoue 2 fois puis reussit
                if (attempt < 3) {
                    throw new ResponseStatusException(HttpStatus.SERVICE_UNAVAILABLE, "Panne passagère");
                }
                return VALID;
            case "UNAVAILABLE":
                throw new ResponseStatusException(HttpStatus.SERVICE_UNAVAILABLE, "Service indisponible");
            case "LATENCY":
                Thread.sleep(LATENCY_MS);
                return VALID;
            case "CORRUPTED": // reponse HTTP 200, mais contenu inutilisable
                return new SimulatedStudent(null, "", null, "###");
            case "DATABASE":
                throw new DataAccessResourceFailureException("Base student_db inaccessible (simulation)");
            default:
                throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Simulation inconnue : " + type);
        }
    }
}
