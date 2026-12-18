package com.tanks.battle;

import com.tanks.model.TurnAction;

/**
 * Запись одного хода в журнале боя: кто ходил и какое действие выполнил.
 * Журнал позволяет повторить бой ход в ход.
 *
 * @param tankId идентификатор танка
 * @param action фактически выполненное действие
 */
public record TurnRecord(String tankId, TurnAction action) {
}