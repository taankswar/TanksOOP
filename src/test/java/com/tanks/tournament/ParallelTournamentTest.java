package com.tanks.tournament;

import com.tanks.bot.*;
import com.tanks.model.TankType;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class ParallelTournamentTest {

    private List<Participant> three() {
        return List.of(
                new Participant("Aggro", TankType.LIGHT, new AggressiveStrategy()),
                new Participant("Def", TankType.HEAVY, new DefensiveStrategy()),
                new Participant("Sniper", TankType.MEDIUM, new SniperStrategy()));
    }

    @Test
    void parallelEqualsSequential() {
        Tournament t = new Tournament(three(), 100L);
        TournamentReport seq = t.run();
        TournamentReport par = new ParallelTournament(t, 4).run();

        assertEquals(seq.matches(), par.matches());
        assertEquals(seq.standings(), par.standings());
    }

    @Test
    void parallelDeterministicAcrossRuns() {
        Tournament t = new Tournament(three(), 100L);
        assertEquals(new ParallelTournament(t, 4).run().standings(),
                new ParallelTournament(t, 4).run().standings());
    }
}