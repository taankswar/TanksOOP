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
}