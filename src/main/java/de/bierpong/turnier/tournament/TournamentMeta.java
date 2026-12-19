package de.bierpong.turnier.tournament;

import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;

/**
 * Metadaten, die aus dem Turnier-JSON des Frontends gelesen werden.
 * Reine Funktion ohne Spring-Abhängigkeiten, daher leicht zu testen.
 */
public record TournamentMeta(String name, LocalDate date, String mode, String champion) {

    static final Set<String> MODES = Set.of("groups", "cl", "league", "swiss", "ko");
    private static final int MAX_NAME = 255;

    /**
     * Prüft das Dokument und liest die Metadaten aus.
     *
     * @throws InvalidTournamentException wenn Pflichtfelder fehlen oder ungültig sind
     */
    public static TournamentMeta from(Map<String, Object> data) {
        if (data == null) {
            throw new InvalidTournamentException("Turnierdaten fehlen.");
        }
        String name = text(data.get("name"));
        if (name == null || name.isBlank()) {
            throw new InvalidTournamentException("Das Turnier braucht einen Namen.");
        }
        if (name.length() > MAX_NAME) {
            name = name.substring(0, MAX_NAME);
        }
        String mode = text(data.get("mode"));
        if (!MODES.contains(mode)) {
            throw new InvalidTournamentException("Unbekannter Spielmodus: " + mode);
        }
        if (!(data.get("teams") instanceof List<?>) || !(data.get("matches") instanceof List<?>)) {
            throw new InvalidTournamentException("Felder 'teams' und 'matches' müssen Listen sein.");
        }
        return new TournamentMeta(name.trim(), parseDate(text(data.get("date"))), mode, championName(data));
    }

    private static LocalDate parseDate(String value) {
        if (value == null || value.isBlank()) {
            return null;
        }
        try {
            return LocalDate.parse(value);
        } catch (DateTimeParseException e) {
            throw new InvalidTournamentException("Ungültiges Datum: " + value);
        }
    }

    /** Das Frontend speichert die Team-ID des Siegers; hier wird der Teamname aufgelöst. */
    private static String championName(Map<String, Object> data) {
        String championId = text(data.get("champion"));
        if (championId == null) {
            return null;
        }
        for (Object o : (List<?>) data.get("teams")) {
            if (o instanceof Map<?, ?> team && Objects.equals(championId, text(team.get("id")))) {
                return text(team.get("name"));
            }
        }
        return null;
    }

    private static String text(Object value) {
        return value == null ? null : value.toString();
    }
}
