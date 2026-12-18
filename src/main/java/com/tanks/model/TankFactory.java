package com.tanks.model;

/**
 * Фабрика танков (паттерн Фабрика).
 * Создаёт конкретный класс техники по типу, скрывая конструкторы от клиента.
 */
public final class TankFactory {

    private TankFactory() {
    }

    /**
     * Создаёт танк заданного типа.
     *
     * @param type   тип техники
     * @param id     уникальный идентификатор
     * @param pos    стартовая позиция
     * @param facing стартовое направление
     * @return новый танк конкретного класса
     */
    public static Tank create(TankType type, String id, Position pos, Direction facing) {
        return switch (type) {
            case LIGHT -> new LightTank(id, pos, facing);
            case MEDIUM -> new MediumTank(id, pos, facing);
            case HEAVY -> new HeavyTank(id, pos, facing);
        };
    }

    /**
     * Определяет тип техники по конкретному классу танка.
     *
     * @param tank танк
     * @return тип техники
     */
    public static TankType typeOf(Tank tank) {
        if (tank instanceof LightTank) return TankType.LIGHT;
        if (tank instanceof MediumTank) return TankType.MEDIUM;
        if (tank instanceof HeavyTank) return TankType.HEAVY;
        throw new IllegalArgumentException("Неизвестный тип танка: " + tank.getClass());
    }
}