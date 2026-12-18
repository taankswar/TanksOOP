package com.tanks.battle;

import com.tanks.model.GameEvent;

import java.util.List;

/**
 * Итог боя: победитель, число ходов, журнал ходов и событий.
 *
 * @param seed        зерно карты
 * @param winnerId    id победителя или null при ничьей (лимит ходов)
 * @param turnsPlayed количество выполненных ходов
 * @param moves       журнал ходов для повтора
 * @param events      журнал событий для отображения
 */
public record BattleResult(
        long seed,
        String winnerId,
        int turnsPlayed,
        List<TurnRecord> moves,
        List<GameEvent> events
) {
    /**
     * @return true, если бой закончился ничьей по лимиту ходов
     */
    public boolean isDraw() {
        return winnerId == null;
    }
}