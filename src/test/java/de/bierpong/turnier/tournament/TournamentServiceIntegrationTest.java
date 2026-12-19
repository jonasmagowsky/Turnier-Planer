package de.bierpong.turnier.tournament;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.testcontainers.service.connection.ServiceConnection;
import org.testcontainers.containers.PostgreSQLContainer;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;

import java.util.List;
import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

/**
 * Integrationstest gegen ein echtes PostgreSQL in einem Wegwerf-Container (inkl. Flyway-Migration).
 * Läuft nur, wenn Docker verfügbar ist, sonst wird er übersprungen.
 */
@SpringBootTest
@Testcontainers(disabledWithoutDocker = true)
class TournamentServiceIntegrationTest {

    @Container
    @ServiceConnection
    static PostgreSQLContainer<?> postgres = new PostgreSQLContainer<>("postgres:17-alpine");

    @Autowired
    TournamentService service;

    @Autowired
    TournamentRepository repository;

    @Test
    void speichertLaedtAktualisiertUndLoescht() {
        Map<String, Object> t = new java.util.HashMap<>(TournamentMetaTest.tournament());
        service.save("abc123", t);

        assertThat(service.get("abc123")).containsEntry("name", "  Winter Cup  ");
        assertThat(service.findSummaries()).extracting(TournamentSummary::name).containsExactly("Winter Cup");

        t.put("champion", "t1");
        service.save("abc123", t);
        assertThat(repository.findById("abc123")).get().extracting(Tournament::getChampion).isEqualTo("Becherbrecher");

        service.delete("abc123");
        assertThat(repository.count()).isZero();
    }

    @Test
    void importIstAllesOderNichts() {
        Map<String, Object> ok = new java.util.HashMap<>(TournamentMetaTest.tournament());
        ok.put("id", "ok1");
        Map<String, Object> kaputt = new java.util.HashMap<>(TournamentMetaTest.tournament());
        kaputt.put("id", "bad1");
        kaputt.put("mode", "unbekannt");

        assertThatThrownBy(() -> service.importAll(List.of(ok, kaputt))).isInstanceOf(InvalidTournamentException.class);
        assertThat(repository.existsById("ok1")).isFalse();
    }
}
