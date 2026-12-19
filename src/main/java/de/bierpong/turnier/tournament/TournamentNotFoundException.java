package de.bierpong.turnier.tournament;

/** Es gibt kein Turnier mit dieser ID (führt zu HTTP 404). */
public class TournamentNotFoundException extends RuntimeException {

    public TournamentNotFoundException(String id) {
        super("Turnier nicht gefunden: " + id);
    }
}
