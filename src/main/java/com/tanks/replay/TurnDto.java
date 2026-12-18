package com.tanks.replay;

import com.tanks.battle.TurnRecord;
import com.tanks.model.*;

/**
 * DTO одного хода для JSON. Тип действия хранится строкой.
 *
 * @param tankId    кто ходил
 * @param action    тип действия: MOVE, ROTATE, SHOOT, PASS
 * @param cells     клетки (для MOVE, иначе 0)
 * @param direction направление (для ROTATE, иначе null)
 */
public record TurnDto(String tankId, String action, int cells, Direction direction) {

    /**
     * Преобразует запись журнала в DTO.
     */
    public static TurnDto from(TurnRecord record) {
        TurnAction a = record.action();
        if (a instanceof MoveAction m) return new TurnDto(record.tankId(), "MOVE", m.cells(), null);
        if (a instanceof RotateAction r) return new TurnDto(record.tankId(), "ROTATE", 0, r.newDirection());
        if (a instanceof ShootAction) return new TurnDto(record.tankId(), "SHOOT", 0, null);
        return new TurnDto(record.tankId(), "PASS", 0, null);
    }

    /**
     * Преобразует DTO обратно в запись журнала.
     */
    public TurnRecord toRecord() {
        TurnAction a = switch (action) {
            case "MOVE" -> new MoveAction(cells);
            case "ROTATE" -> new RotateAction(direction);
            case "SHOOT" -> new ShootAction();
            default -> new PassAction();
        };
        return new TurnRecord(tankId, a);
    }
}