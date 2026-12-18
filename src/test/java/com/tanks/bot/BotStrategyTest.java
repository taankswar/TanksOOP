package com.tanks.bot;

import com.tanks.engine.GameEngine;
import com.tanks.model.*;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class BotStrategyTest {

    /** Партия как в Main: T1 лёгкий (2,2), T2 тяжёлый (17,17). */
    private Game newBattle(long seed) {
        Game game = new Game(seed, 20, 20);
        game.getBoard().setCell(2, 2, Board.EMPTY);
        game.getBoard().setCell(17, 17, Board.EMPTY);
        game.addTank(new LightTank("T1", new Position(2, 2), Direction.RIGHT));
        game.addTank(new HeavyTank("T2", new Position(17, 17), Direction.LEFT));
        return game;
    }

    private void assertLegal(TurnAction action, Tank tank, Game game) {
        assertNotNull(action, "Стратегия обязана вернуть ход");
        if (action instanceof MoveAction m) {
            assertTrue(tank.canMove(m.cells()), "Движение в пределах подвижности");
            assertTrue(game.maxPassableCells(tank.getPosition(), tank.getFacing(),
                    tank.getStats().mobility()) >= m.cells(), "Путь должен быть свободен");
        } else if (action instanceof RotateAction r) {
            assertTrue(tank.canRotate(r.newDirection()));
        } else if (action instanceof ShootAction) {
            assertTrue(tank.canShoot(), "Выстрел только с боезапасом");
        }
        // PassAction допустим всегда
    }

    @Test
    void aggressiveReturnsLegalAction() {
        Game game = newBattle(42L);
        BotStrategy s = new AggressiveStrategy();
        for (Tank t : game.getTanks()) {
            assertLegal(s.decideTurn(t, game), t, game);
        }
    }

    @Test
    void defensiveReturnsLegalAction() {
        Game game = newBattle(42L);
        BotStrategy s = new DefensiveStrategy();
        for (Tank t : game.getTanks()) {
            assertLegal(s.decideTurn(t, game), t, game);
        }
    }

    @Test
    void sniperReturnsLegalAction() {
        Game game = newBattle(42L);
        BotStrategy s = new SniperStrategy();
        for (Tank t : game.getTanks()) {
            assertLegal(s.decideTurn(t, game), t, game);
        }
    }

    @Test
    void botUsesLambdaStrategy() {
        // BotStrategy — функциональный интерфейс: стратегию можно задать лямбдой
        Game game = newBattle(42L);
        Bot bot = new Bot("T1", (self, g) -> new PassAction());
        assertInstanceOf(PassAction.class, bot.decideTurn(game));
    }

    @Test
    void strategyCanBeChangedAtRuntime() {
        Game game = newBattle(42L);
        Bot bot = new Bot("T1", (self, g) -> new PassAction());
        assertInstanceOf(PassAction.class, bot.decideTurn(game));

        bot.setStrategy(new AggressiveStrategy());
        assertLegal(bot.decideTurn(game), game.findTank("T1"), game);
    }

    @Test
    void strategiesAreDeterministic() {
        Game g1 = newBattle(42L);
        Game g2 = newBattle(42L);
        BotStrategy s = new AggressiveStrategy();
        assertEquals(
                s.decideTurn(g1.findTank("T1"), g1),
                s.decideTurn(g2.findTank("T1"), g2),
                "Одинаковая позиция — одинаковый ход");
    }

    @Test
    void fullBattleAggressiveVsDefensiveDoesNotThrow() {
        Game game = newBattle(42L);
        GameEngine engine = new GameEngine(game);
        Bot bot1 = new Bot("T1", new AggressiveStrategy());
        Bot bot2 = new Bot("T2", new DefensiveStrategy());

        boolean finished = false;
        for (int turn = 0; turn < 300; turn++) {
            Tank current = engine.getCurrentTank();
            Bot bot = current.getId().equals("T1") ? bot1 : bot2;
            List<GameEvent> events = engine.executeTurn(current.getId(), bot.decideTurn(game));
            if (events.stream().anyMatch(e -> e instanceof GameOverEvent)) {
                finished = true;
                break;
            }
            engine.nextTurn();
        }
        // Партия либо закончилась победой, либо упёрлась в лимит (ничья) — без исключений
        assertTrue(finished || game.getTanks().stream().anyMatch(t -> !t.isDestroyed()));
    }
}