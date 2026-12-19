package de.bierpong.turnier.tournament;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface TournamentRepository extends JpaRepository<Tournament, String> {

    List<Tournament> findAllByOrderByEventDateDescCreatedAtDesc();
}
