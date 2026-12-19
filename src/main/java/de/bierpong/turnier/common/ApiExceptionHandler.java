package de.bierpong.turnier.common;

import de.bierpong.turnier.tournament.InvalidTournamentException;
import de.bierpong.turnier.tournament.TournamentNotFoundException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ProblemDetail;
import org.springframework.orm.ObjectOptimisticLockingFailureException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

/** Übersetzt Fachfehler in einheitliche HTTP-Antworten (RFC 9457 Problem Details). */
@RestControllerAdvice
public class ApiExceptionHandler {

    @ExceptionHandler(TournamentNotFoundException.class)
    public ProblemDetail notFound(TournamentNotFoundException e) {
        return ProblemDetail.forStatusAndDetail(HttpStatus.NOT_FOUND, e.getMessage());
    }

    @ExceptionHandler(InvalidTournamentException.class)
    public ProblemDetail invalid(InvalidTournamentException e) {
        return ProblemDetail.forStatusAndDetail(HttpStatus.BAD_REQUEST, e.getMessage());
    }

    @ExceptionHandler(ObjectOptimisticLockingFailureException.class)
    public ProblemDetail conflict(ObjectOptimisticLockingFailureException e) {
        return ProblemDetail.forStatusAndDetail(HttpStatus.CONFLICT,
                "Das Turnier wurde gleichzeitig an anderer Stelle geändert. Bitte neu laden.");
    }
}
