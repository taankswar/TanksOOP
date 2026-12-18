package com.tanks.battle;

import com.tanks.bot.*;
import com.tanks.model.*;
import org.junit.jupiter.api.Test;

import java.io.ByteArrayOutputStream;
import java.io.PrintStream;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;

class BattleRunnerTest {

    private Map<String, Bot> bots(BotStrategy s1, BotStrategy s2) {
        return Map.of(
                "T1", new Bot("T1", s1),
                "T2", new Bot("T2", s2));
    }

    @Test
    void alignedBattleEndsWithWinner() {
        // Контролируемая позиция: танки на одной линии, путь чист
        Game game = new Game(42L, 20, 20);
        for (int x = 2; x <= 10; x++) {
            game.getBoard().setCell(x, 2, Board.EMPTY);
        }
        game.addTank(new LightTank("T1", new Position(2, 2), Direction.RIGHT));
        game.addTank(new HeavyTank("T2", new Position(10, 2), Direction.LEFT));

        // Лёгкий не пробивает лоб тяжёлого (40 < 80), тяжёлый пробивает лоб лёгкого (75 > 30)
        BattleResult result = new BattleRunner().run(game,
                bots(new AggressiveStrategy(), new AggressiveStrategy()));

        assertEquals("T2", result.winnerId());
        assertFalse(result.isDraw());
        assertTrue(result.events().stream().anyMatch(e -> e instanceof TankDestroyedEvent));
        assertTrue(result.events().stream().anyMatch(e -> e instanceof GameOverEvent));
    }

    @Test
    void journalRecordsEveryTurn() {
        BattleResult r = new BattleRunner().run(
                Battles.standard1v1(42L, TankType.LIGHT, TankType.HEAVY),
                bots(new AggressiveStrategy(), new DefensiveStrategy()));

        assertEquals(r.turnsPlayed(), r.moves().size());
        // Ходы чередуются: T1, T2, T1, T2...
        for (int i = 0; i < r.moves().size(); i++) {
            assertEquals(i % 2 == 0 ? "T1" : "T2", r.moves().get(i).tankId());
        }
    }

    @Test
    void sameSeedSameBattle() {
        BattleResult a = new BattleRunner().run(
                Battles.standard1v1(7L, TankType.MEDIUM, TankType.MEDIUM),
                bots(new AggressiveStrategy(), new SniperStrategy()));
        BattleResult b = new BattleRunner().run(
                Battles.standard1v1(7L, TankType.MEDIUM, TankType.MEDIUM),
                bots(new AggressiveStrategy(), new SniperStrategy()));

        assertEquals(a.winnerId(), b.winnerId());
        assertEquals(a.moves(), b.moves());
        assertEquals(a.events(), b.events());
    }

    @Test
    void drawAtTurnLimit() {
        // Два оборонительных тяжёлых танка не успеют убить друг друга за 6 ходов
        BattleResult r = new BattleRunner(6).run(
                Battles.standard1v1(42L, TankType.HEAVY, TankType.HEAVY),
                bots(new DefensiveStrategy(), new DefensiveStrategy()));

        assertNull(r.winnerId());
        assertTrue(r.isDraw());
        assertEquals(6, r.turnsPlayed());
    }

    @Test
    void runnerDoesNotPrintToConsole() {
        // Прямая проверка требования: механика и прогон не печатают в консоль
        PrintStream original = System.out;
        ByteArrayOutputStream buffer = new ByteArrayOutputStream();
        System.setOut(new PrintStream(buffer));
        try {
            new BattleRunner(50).run(
                    Battles.standard1v1(42L, TankType.LIGHT, TankType.HEAVY),
                    bots(new AggressiveStrategy(), new DefensiveStrategy()));
        } finally {
            System.setOut(original);
        }
        assertEquals("", buffer.toString());
    }

    @Test
    void illegalProposalBecomesPass() {
        // Бот предлагает заведомо невозможный ход — runner заменяет пропуском
        BotStrategy illegal = (self, g) -> new MoveAction(99);
        BattleResult r = new BattleRunner(4).run(
                Battles.standard1v1(42L, TankType.LIGHT, TankType.LIGHT),
                bots(illegal, illegal));

        assertEquals(4, r.turnsPlayed());
        assertNull(r.winnerId());
        assertTrue(r.moves().stream().allMatch(m -> m.action() instanceof PassAction));
    }

    @Test
    void missingBotThrows() {
        Game game = Battles.standard1v1(42L, TankType.LIGHT, TankType.HEAVY);
        assertThrows(IllegalArgumentException.class, () ->
                new BattleRunner().run(game, Map.of("T1", new Bot("T1", new AggressiveStrategy()))));
    }

    @Test
    void factoryCreatesCorrectTypes() {
        Tank light = TankFactory.create(TankType.LIGHT, "X", new Position(0, 0), Direction.UP);
        assertInstanceOf(LightTank.class, light);
        assertEquals(5, light.getStats().mobility());

        Tank heavy = TankFactory.create(TankType.HEAVY, "Y", new Position(1, 1), Direction.DOWN);
        assertInstanceOf(HeavyTank.class, heavy);
        assertEquals(2, heavy.getStats().mobility());
    }

    @Test
    void noPassLoopAggressiveVsDefensive() {
        BattleResult r = new BattleRunner().run(
                Battles.standard1v1(42L, TankType.LIGHT, TankType.HEAVY),
                bots(new AggressiveStrategy(), new DefensiveStrategy()));
        assertNotNull(r.winnerId(), "Бой должен закончиться победой, а не 300 PASS/качелями");
    }
}