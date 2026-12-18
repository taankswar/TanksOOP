package com.tanks.battle;

import com.tanks.model.*;

/**
 * Фабрика стандартных партий. Расстановка как в Main:
 * T1 в (2,2) смотрит вправо, T2 в (17,17) смотрит влево.
 */
public final class Battles {

    public static final int WIDTH = 20;
    public static final int HEIGHT = 20;

    private Battles() {
    }

    /**
     * Создаёт стандартную партию 1 на 1 на случайной карте с заданным зерном.
     * Стартовые клетки очищаются от препятствий.
     *
     * @param seed   зерно генерации карты
     * @param first  тип техники первого танка (T1)
     * @param second тип техники второго танка (T2)
     * @return готовая партия с двумя танками
     */
    public static Game standard1v1(long seed, TankType first, TankType second) {
        Game game = new Game(seed, WIDTH, HEIGHT);
        game.getBoard().setCell(2, 2, Board.EMPTY);
        game.getBoard().setCell(17, 17, Board.EMPTY);
        game.addTank(TankFactory.create(first, "T1", new Position(2, 2), Direction.RIGHT));
        game.addTank(TankFactory.create(second, "T2", new Position(17, 17), Direction.LEFT));
        return game;
    }
}