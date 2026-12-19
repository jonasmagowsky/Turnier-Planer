package de.bierpong.turnier.tournament;

/** Die übermittelten Turnierdaten sind ungültig (führt zu HTTP 400). */
public class InvalidTournamentException extends RuntimeException {

    public InvalidTournamentException(String message) {
        super(message);
    }
}
