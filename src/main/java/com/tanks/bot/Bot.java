package com.tanks.bot;

import com.tanks.model.Game;
import com.tanks.model.TurnAction;

/**
 * Бот — игрок с подключаемой стратегией (паттерн Стратегия).
 * Стратегию можно менять на лету через setStrategy.
 */
public class Bot {

    private final String tankId;
    private BotStrategy strategy;

    /**
     * Создаёт бота для танка с заданной стратегией.
     *
     * @param tankId   идентификатор танка, которым управляет бот
     * @param strategy стратегия выбора хода
     */
    public Bot(String tankId, BotStrategy strategy) {
        this.tankId = tankId;
        this.strategy = strategy;
    }

    /**
     * Выбирает ход для своего танка.
     *
     * @param game текущее состояние партии
     * @return допустимое действие
     */
    public TurnAction decideTurn(Game game) {
        return strategy.decideTurn(game.findTank(tankId), game);
    }

    /**
     * Меняет тактику бота на лету.
     *
     * @param strategy новая стратегия
     */
    public void setStrategy(BotStrategy strategy) {
        this.strategy = strategy;
    }

    public String getTankId() {
        return tankId;
    }

    public BotStrategy getStrategy() {
        return strategy;
    }
}