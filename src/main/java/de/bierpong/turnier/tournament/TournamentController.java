package de.bierpong.turnier.tournament;

import org.springframework.http.ContentDisposition;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.time.Clock;
import java.time.LocalDate;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * REST-API für Turniere.
 *
 * <pre>
 * GET    /api/tournaments           alle Turniere (vollständige JSON-Dokumente)
 * GET    /api/tournaments/summary   schlanke Liste
 * GET    /api/tournaments/{id}      ein Turnier
 * PUT    /api/tournaments/{id}      anlegen oder ersetzen
 * DELETE /api/tournaments/{id}      löschen
 * GET    /api/tournaments/export    Backup aller Turniere als Datei
 * POST   /api/tournaments/import    Backup einspielen
 * </pre>
 */
@RestController
@RequestMapping("/api/tournaments")
public class TournamentController {

    private final TournamentService service;
    private final Clock clock;

    public TournamentController(TournamentService service, Clock clock) {
        this.service = service;
        this.clock = clock;
    }

    @GetMapping
    public List<Map<String, Object>> all() {
        return service.findAll();
    }

    @GetMapping("/summary")
    public List<TournamentSummary> summary() {
        return service.findSummaries();
    }

    @GetMapping("/{id}")
    public Map<String, Object> get(@PathVariable String id) {
        return service.get(id);
    }

    @PutMapping("/{id}")
    public Map<String, Object> put(@PathVariable String id, @RequestBody Map<String, Object> body) {
        return service.save(id, body);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable String id) {
        service.delete(id);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/export")
    public ResponseEntity<Map<String, Object>> export() {
        Map<String, Object> backup = new LinkedHashMap<>();
        backup.put("app", "bierpong");
        backup.put("version", 1);
        backup.put("exported", clock.instant().toString());
        backup.put("tournaments", service.findAll());
        String filename = "bierpong-backup-" + LocalDate.now(clock) + ".json";
        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION, ContentDisposition.attachment().filename(filename).build().toString())
                .contentType(MediaType.APPLICATION_JSON)
                .body(backup);
    }

    @PostMapping("/import")
    public Map<String, Object> importBackup(@RequestBody ImportRequest request) {
        return Map.of("imported", service.importAll(request.tournaments()));
    }

    /** Format des JSON-Backups, wie es Frontend und {@link #export()} erzeugen. */
    public record ImportRequest(List<Map<String, Object>> tournaments) {
    }
}
