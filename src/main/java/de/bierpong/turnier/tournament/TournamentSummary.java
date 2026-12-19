package de.bierpong.turnier.tournament;

import java.time.Instant;
import java.time.LocalDate;

/** Schlanke Listenansicht eines Turniers, z. B. für eine Übersicht oder andere Clients. */
public record TournamentSummary(String id, String name, LocalDate date, String mode, String champion, Instant updatedAt) {

    static TournamentSummary of(Tournament t) {
        return new TournamentSummary(t.getId(), t.getName(), t.getEventDate(), t.getMode(), t.getChampion(), t.getUpdatedAt());
    }
}
