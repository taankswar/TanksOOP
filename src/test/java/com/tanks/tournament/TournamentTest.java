package com.tanks.tournament;

import com.tanks.bot.AggressiveStrategy;
import com.tanks.bot.DefensiveStrategy;
import com.tanks.bot.SniperStrategy;
import com.tanks.model.TankType;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class TournamentTest {

    private List<Participant> three() {
        return List.of(
                new Participant("Aggro", TankType.LIGHT, new AggressiveStrategy()),
                new Participant("Def", TankType.HEAVY, new DefensiveStrategy()),
                new Participant("Sniper", TankType.MEDIUM, new SniperStrategy()));
    }

    @Test
    void threeParticipantsProduceSixMatches() {
        Tournament t = new Tournament(three(), 100L);
        assertEquals(6, t.fixtures().size());
        assertEquals(6, t.playAll().size());
    }

    @Test
    void standingsSortedByPointsDesc() {
        Tournament t = new Tournament(three(), 100L);
        List<Standing> table = t.run().standings();
        for (int i = 1; i < table.size(); i++) {
            assertTrue(table.get(i - 1).points() >= table.get(i).points());
        }
    }

    @Test
    void deterministicStandings() {
        Tournament t1 = new Tournament(three(), 100L);
        Tournament t2 = new Tournament(three(), 100L);
        assertEquals(t1.run().standings(), t2.run().standings());
    }

    @Test
    void pointsSumIsConsistent() {
        Tournament t = new Tournament(three(), 100L);
        TournamentReport report = t.run();
        // За матч начисляется 3 очка (победа) или 2 (ничья 1+1)
        int expected = report.matches().stream()
                .mapToInt(m -> m.winner() == null ? 2 : 3).sum();
        int actual = report.standings().stream().mapToInt(Standing::points).sum();
        assertEquals(expected, actual);
    }

    @Test
    void aggregationWinDrawLoss() {
        Tournament t = new Tournament(List.of(
                new Participant("A", TankType.LIGHT, new AggressiveStrategy()),
                new Participant("B", TankType.HEAVY, new DefensiveStrategy())), 1L);

        List<MatchResult> matches = List.of(
                new MatchResult("A", "B", 1L, "A"),  // A победил
                new MatchResult("B", "A", 2L, null)); // ничья
        List<Standing> table = t.standings(matches);

        Standing a = table.stream().filter(s -> s.name().equals("A")).findFirst().orElseThrow();
        Standing b = table.stream().filter(s -> s.name().equals("B")).findFirst().orElseThrow();
        assertEquals(4, a.points()); // 3 + 1
        assertEquals(1, b.points()); // 0 + 1
        assertEquals(1, a.wins());
        assertEquals(1, a.draws());
        assertEquals(1, b.losses());
        assertEquals("A", table.get(0).name()); // A выше
    }

    @Test
    void tieBrokenByName() {
        Tournament t = new Tournament(List.of(
                new Participant("Z", TankType.LIGHT, new AggressiveStrategy()),
                new Participant("A", TankType.HEAVY, new DefensiveStrategy())), 1L);
        List<MatchResult> matches = List.of(
                new MatchResult("Z", "A", 1L, null),
                new MatchResult("A", "Z", 2L, null));
        List<Standing> table = t.standings(matches);
        assertEquals("A", table.get(0).name()); // равные очки -> имя по алфавиту
    }
}