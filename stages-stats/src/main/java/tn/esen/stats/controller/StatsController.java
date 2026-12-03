package tn.esen.stats.controller;

import org.springframework.web.bind.annotation.*;
import tn.esen.stats.model.InternshipRecord;
import tn.esen.stats.repository.InternshipRepository;

import java.util.LinkedHashMap;
import java.util.Map;

@RestController
@RequestMapping("/stats")
public class StatsController {
    private final InternshipRepository repository;

    public StatsController(InternshipRepository repository) {
        this.repository = repository;
    }

    @GetMapping({"/conventions-par-statut", "/by-status"})
    public Map<String, Long> countByStatus() {
        Map<String, Long> result = new LinkedHashMap<>();
        for (Object[] row : repository.countByStatus()) {
            result.put(((InternshipRecord.Status) row[0]).name(), ((Number) row[1]).longValue());
        }
        return result;
    }

    @GetMapping("/by-program")
    public Map<String, Long> countByProgram(@RequestParam(required = false) String status) {
        Map<String, Long> result = new LinkedHashMap<>();
        var rows = status == null ? repository.countByProgram()
                : repository.countByProgramAndStatus(InternshipRecord.Status.valueOf(status.toUpperCase()));
        for (Object[] row : rows) {
            result.put(String.valueOf(row[0]), ((Number) row[1]).longValue());
        }
        return result;
    }

    @GetMapping("/by-company")
    public Map<String, Long> countByCompany() {
        Map<String, Long> result = new LinkedHashMap<>();
        for (Object[] row : repository.countByCompany()) {
            result.put(String.valueOf(row[0]), ((Number) row[1]).longValue());
        }
        return result;
    }

    @GetMapping("/approved-count")
    public Map<String, Long> approvedCount() {
        return Map.of("APPROVED", repository.countByStatus(InternshipRecord.Status.APPROVED));
    }
}
