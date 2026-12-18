package com.tanks.replay;

import com.tanks.battle.BattleResult;
import com.tanks.battle.Battles;
import com.tanks.battle.TurnRecord;
import com.tanks.engine.GameEngine;
import com.tanks.model.*;

import java.util.ArrayList;
import java.util.List;

/**
 * Воспроизводит бой из журнала ходов на новой партии с тем же seed.
 * Боты не используются — применяются записанные ходы.
 */
public class Replayer {

    /**
     * Проигрывает записанный бой.
     *
     * @param record запись боя
     * @return результат, идентичный оригинальному прогону
     */
    public BattleResult replay(BattleRecord record) {
        Game game = Battles.standard1v1(record.seed(), record.first(), record.second());
        GameEngine engine = new GameEngine(game);

        List<TurnRecord> moves = new ArrayList<>();
        List<GameEvent> allEvents = new ArrayList<>();
        String winner = null;
        int turnsPlayed = 0;

        for (TurnDto dto : record.moves()) {
            // Пропускаем уничтоженные танки, как это делает BattleRunner
            while (engine.getCurrentTank().isDestroyed()) {
                engine.nextTurn();
            }

            TurnRecord r = dto.toRecord();
            List<GameEvent> events = engine.executeTurn(r.tankId(), r.action());
            moves.add(r);
            allEvents.addAll(events);
            turnsPlayed++;

            GameOverEvent over = findGameOver(events);
            if (over != null) {
                winner = over.winnerId();
                break;
            }
            engine.nextTurn();
        }

        return new BattleResult(record.seed(), winner, turnsPlayed, moves, allEvents);
    }

    private GameOverEvent findGameOver(List<GameEvent> events) {
        return events.stream()
                .filter(e -> e instanceof GameOverEvent)
                .map(e -> (GameOverEvent) e)
                .findFirst()
                .orElse(null);
    }
}