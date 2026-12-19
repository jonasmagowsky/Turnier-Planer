package de.bierpong.turnier.tournament;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import jakarta.persistence.Version;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;

import java.time.Instant;
import java.time.LocalDate;
import java.util.Map;

/**
 * Ein Turnier.
 *
 * <p>Das vollständige Turnier (Teams, Spiele, Kosten, Regeln …) liegt als JSON-Dokument
 * in der Spalte {@code data} (PostgreSQL {@code jsonb}). Die Spalten daneben sind daraus
 * abgeleitete Metadaten, damit Listen, Sortierung und Auswertungen direkt per SQL gehen.
 * Das Frontend bleibt so die einzige Stelle mit Turnierlogik, das Backend kümmert sich um
 * Persistenz, Validierung und Export.</p>
 */
@Entity
@Table(name = "tournament")
public class Tournament {

    @Id
    @Column(length = 64)
    private String id;

    @Column(nullable = false)
    private String name;

    @Column(name = "event_date")
    private LocalDate eventDate;

    @Column(nullable = false, length = 20)
    private String mode;

    private String champion;

    @JdbcTypeCode(SqlTypes.JSON)
    @Column(nullable = false, columnDefinition = "jsonb")
    private Map<String, Object> data;

    @Column(name = "created_at", nullable = false)
    private Instant createdAt;

    @Column(name = "updated_at", nullable = false)
    private Instant updatedAt;

    @Version
    private long version;

    protected Tournament() {
        // für JPA
    }

    public Tournament(String id, Instant now) {
        this.id = id;
        this.createdAt = now;
        this.updatedAt = now;
    }

    /** Übernimmt ein neues Turnier-Dokument samt abgeleiteter Metadaten. */
    public void apply(Map<String, Object> data, TournamentMeta meta, Instant now) {
        this.data = data;
        this.name = meta.name();
        this.eventDate = meta.date();
        this.mode = meta.mode();
        this.champion = meta.champion();
        this.updatedAt = now;
    }

    public String getId() { return id; }
    public String getName() { return name; }
    public LocalDate getEventDate() { return eventDate; }
    public String getMode() { return mode; }
    public String getChampion() { return champion; }
    public Map<String, Object> getData() { return data; }
    public Instant getCreatedAt() { return createdAt; }
    public Instant getUpdatedAt() { return updatedAt; }
    public long getVersion() { return version; }
}
