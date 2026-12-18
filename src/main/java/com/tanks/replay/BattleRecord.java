package com.tanks.replay;

import com.tanks.model.TankType;

import java.util.List;

/**
 * Полная запись боя для повтора: зерно карты, типы техники и журнал ходов.
 *
 * @param seed   зерно карты
 * @param first  тип техники T1
 * @param second тип техники T2
 * @param moves  журнал ходов
 */
public record BattleRecord(long seed, TankType first, TankType second, List<TurnDto> moves) {
}