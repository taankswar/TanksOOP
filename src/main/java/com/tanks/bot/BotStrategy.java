package com.tanks.bot;

import com.tanks.model.Game;
import com.tanks.model.Tank;
import com.tanks.model.TurnAction;

/**
 * Стратегия поведения бота (паттерн Стратегия).
 * Реализации обязаны возвращать только допустимые ходы.
 * Стратегии детерминированы: одинаковая позиция даёт одинаковый ход.
 */
@FunctionalInterface
public interface BotStrategy {

    /**
     * Выбирает ход для танка в текущей позиции.
     *
     * @param self танк, который ходит
     * @param game текущее состояние партии (только чтение)
     * @return допустимое действие
     */
    TurnAction decideTurn(Tank self, Game game);
}