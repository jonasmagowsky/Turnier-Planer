package de.bierpong.turnier.tournament;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Clock;
import java.time.Instant;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.regex.Pattern;

/** Anwendungslogik rund um das Speichern, Laden, Löschen und Importieren von Turnieren. */
@Service
@Transactional(readOnly = true)
public class TournamentService {

    private static final Pattern ID = Pattern.compile("[A-Za-z0-9_-]{1,64}");

    private final TournamentRepository repository;
    private final Clock clock;

    public TournamentService(TournamentRepository repository, Clock clock) {
        this.repository = repository;
        this.clock = clock;
    }

    public List<Map<String, Object>> findAll() {
        return repository.findAllByOrderByEventDateDescCreatedAtDesc().stream().map(Tournament::getData).toList();
    }

    public List<TournamentSummary> findSummaries() {
        return repository.findAllByOrderByEventDateDescCreatedAtDesc().stream().map(TournamentSummary::of).toList();
    }

    public Map<String, Object> get(String id) {
        return repository.findById(id).map(Tournament::getData).orElseThrow(() -> new TournamentNotFoundException(id));
    }

    /** Legt das Turnier an oder ersetzt es (Upsert), wie es das Frontend nach jeder Änderung schickt. */
    @Transactional
    public Map<String, Object> save(String id, Map<String, Object> data) {
        validateId(id);
        if (data == null || !Objects.equals(id, data.get("id"))) {
            throw new InvalidTournamentException("Die ID im Pfad passt nicht zur ID im Turnier.");
        }
        TournamentMeta meta = TournamentMeta.from(data);
        Instant now = clock.instant();
        Tournament tournament = repository.findById(id).orElseGet(() -> new Tournament(id, now));
        tournament.apply(data, meta, now);
        return repository.save(tournament).getData();
    }

    @Transactional
    public void delete(String id) {
        if (!repository.existsById(id)) {
            throw new TournamentNotFoundException(id);
        }
        repository.deleteById(id);
    }

    /** Importiert eine Liste von Turnieren (z. B. ein JSON-Backup aus dem Frontend). Alles oder nichts. */
    @Transactional
    public int importAll(List<Map<String, Object>> tournaments) {
        if (tournaments == null || tournaments.isEmpty()) {
            throw new InvalidTournamentException("Die Importdatei enthält keine Turniere.");
        }
        for (Map<String, Object> t : tournaments) {
            Object id = t == null ? null : t.get("id");
            save(id == null ? null : id.toString(), t);
        }
        return tournaments.size();
    }

    private static void validateId(String id) {
        if (id == null || !ID.matcher(id).matches()) {
            throw new InvalidTournamentException("Ungültige Turnier-ID.");
        }
    }
}
