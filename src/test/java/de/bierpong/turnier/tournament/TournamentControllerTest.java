package de.bierpong.turnier.tournament;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.context.TestConfiguration;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Primary;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.time.Clock;
import java.time.Instant;
import java.time.ZoneId;
import java.util.List;
import java.util.Map;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(TournamentController.class)
class TournamentControllerTest {

    @TestConfiguration
    static class FixedClock {
        @Bean
        @Primary
        Clock fixedClock() {
            return Clock.fixed(Instant.parse("2026-12-19T18:00:00Z"), ZoneId.of("Europe/Berlin"));
        }
    }

    @Autowired
    MockMvc mvc;

    @MockitoBean
    TournamentService service;

    @Test
    void listetAlleTurniere() throws Exception {
        when(service.findAll()).thenReturn(List.of(Map.of("id", "abc", "name", "Winter Cup")));

        mvc.perform(get("/api/tournaments"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].name").value("Winter Cup"));
    }

    @Test
    void speichertTurnier() throws Exception {
        when(service.save(eq("abc"), any())).thenReturn(Map.of("id", "abc", "name", "Winter Cup"));

        mvc.perform(put("/api/tournaments/abc").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"id\":\"abc\",\"name\":\"Winter Cup\",\"mode\":\"ko\",\"teams\":[],\"matches\":[]}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value("abc"));
    }

    @Test
    void ungueltigeDatenGeben400() throws Exception {
        when(service.save(eq("abc"), any())).thenThrow(new InvalidTournamentException("Das Turnier braucht einen Namen."));

        mvc.perform(put("/api/tournaments/abc").contentType(MediaType.APPLICATION_JSON).content("{\"id\":\"abc\"}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.detail").value("Das Turnier braucht einen Namen."));
    }

    @Test
    void unbekanntesTurnierGibt404() throws Exception {
        doThrow(new TournamentNotFoundException("xyz")).when(service).delete("xyz");

        mvc.perform(delete("/api/tournaments/xyz")).andExpect(status().isNotFound());
    }

    @Test
    void loeschenGibt204() throws Exception {
        mvc.perform(delete("/api/tournaments/abc")).andExpect(status().isNoContent());
        verify(service).delete("abc");
    }

    @Test
    void exportLiefertDatei() throws Exception {
        when(service.findAll()).thenReturn(List.of());

        mvc.perform(get("/api/tournaments/export"))
                .andExpect(status().isOk())
                .andExpect(header().string("Content-Disposition", "attachment; filename=\"bierpong-backup-2026-12-19.json\""))
                .andExpect(jsonPath("$.app").value("bierpong"));
    }
}
