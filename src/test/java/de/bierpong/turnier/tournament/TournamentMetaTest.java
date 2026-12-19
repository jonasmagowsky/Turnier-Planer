package de.bierpong.turnier.tournament;

import org.junit.jupiter.api.Test;

import java.time.LocalDate;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class TournamentMetaTest {

    static Map<String, Object> tournament() {
        Map<String, Object> t = new HashMap<>();
        t.put("id", "abc123");
        t.put("name", "  Winter Cup  ");
        t.put("date", "2026-12-19");
        t.put("mode", "groups");
        t.put("teams", List.of(Map.of("id", "t1", "name", "Becherbrecher"), Map.of("id", "t2", "name", "Pong Kong")));
        t.put("matches", List.of());
        return t;
    }

    @Test
    void liestMetadatenAus() {
        Map<String, Object> t = tournament();
        t.put("champion", "t2");

        TournamentMeta meta = TournamentMeta.from(t);

        assertThat(meta.name()).isEqualTo("Winter Cup");
        assertThat(meta.date()).isEqualTo(LocalDate.of(2026, 12, 19));
        assertThat(meta.mode()).isEqualTo("groups");
        assertThat(meta.champion()).isEqualTo("Pong Kong");
    }

    @Test
    void ohneSiegerUndDatumIstErlaubt() {
        Map<String, Object> t = tournament();
        t.remove("date");

        TournamentMeta meta = TournamentMeta.from(t);

        assertThat(meta.date()).isNull();
        assertThat(meta.champion()).isNull();
    }

    @Test
    void lehntFehlendenNamenAb() {
        Map<String, Object> t = tournament();
        t.put("name", " ");

        assertThatThrownBy(() -> TournamentMeta.from(t)).isInstanceOf(InvalidTournamentException.class);
    }

    @Test
    void lehntUnbekanntenModusAb() {
        Map<String, Object> t = tournament();
        t.put("mode", "beerball");

        assertThatThrownBy(() -> TournamentMeta.from(t)).hasMessageContaining("Spielmodus");
    }

    @Test
    void lehntUngueltigesDatumAb() {
        Map<String, Object> t = tournament();
        t.put("date", "19.12.2026");

        assertThatThrownBy(() -> TournamentMeta.from(t)).hasMessageContaining("Datum");
    }
}
