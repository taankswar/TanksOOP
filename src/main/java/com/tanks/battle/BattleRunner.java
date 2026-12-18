package com.tanks.battle;

import com.tanks.bot.Bot;
import com.tanks.engine.GameEngine;
import com.tanks.model.*;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

/**
 * Прогоняет партию ботов до победы или лимита ходов.
 * Не выводит ничего в консоль — только возвращает результат с журналом.
 */
public class BattleRunner {

    /** Лимит ходов по умолчанию: защита от бесконечной ничьей. */
    public static final int DEFAULT_MAX_TURNS = 300;

    private final int maxTurns;

    public BattleRunner() {
        this(DEFAULT_MAX_TURNS);
    }

    /**
     * @param maxTurns лимит ходов; по достижении фиксируется ничья
     */
    public BattleRunner(int maxTurns) {
        if (maxTurns <= 0) {
            throw new IllegalArgumentException("Лимит ходов должен быть положительным");
        }
        this.maxTurns = maxTurns;
    }

    /**
     * Прогоняет бой.
     *
     * @param game партия с расставленными танками
     * @param bots боты по id танков (для каждого танка должен быть бот)
     * @return результат боя с журналами
     */
    public BattleResult run(Game game, Map<String, Bot> bots) {
        for (Tank tank : game.getTanks()) {
            if (!bots.containsKey(tank.getId())) {
                throw new IllegalArgumentException("Нет бота для танка " + tank.getId());
            }
        }

        GameEngine engine = new GameEngine(game);
        List<TurnRecord> moves = new ArrayList<>();
        List<GameEvent> allEvents = new ArrayList<>();
        String winner = null;
        int turnsPlayed = 0;

        for (int turn = 0; turn < maxTurns; turn++) {
            Tank current = engine.getCurrentTank();

            if (current.isDestroyed()) {
                engine.nextTurn();
                continue;
            }

            TurnAction proposed = bots.get(current.getId()).decideTurn(game);
            TurnAction actual = proposed;
            List<GameEvent> events;
            try {
                events = engine.executeTurn(current.getId(), proposed);
            } catch (IllegalArgumentException | IllegalStateException e) {
                // Бот не имеет права ронять партию: недопустимое предложение
                // заменяется пропуском, в журнал пишется фактический ход.
                actual = new PassAction();
                events = engine.executeTurn(current.getId(), actual);
            }

            moves.add(new TurnRecord(current.getId(), actual));
            allEvents.addAll(events);
            turnsPlayed++;

            GameOverEvent over = findGameOver(events);
            if (over != null) {
                winner = over.winnerId();
                break;
            }
            engine.nextTurn();
        }

        return new BattleResult(game.getSeed(), winner, turnsPlayed, moves, allEvents);
    }

    private GameOverEvent findGameOver(List<GameEvent> events) {
        return events.stream()
                .filter(e -> e instanceof GameOverEvent)
                .map(e -> (GameOverEvent) e)
                .findFirst()
                .orElse(null);
    }
}