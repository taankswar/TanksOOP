package com.tanks.persistence;

import com.tanks.model.Direction;
import com.tanks.model.TankType;

/**
 * Снапшот одного танка для JSON-сериализации.
 */
public record TankSnapshot(
        TankType type,
        String id,
        int x,
        int y,
        Direction facing,
        int hp,
        int ammo
) {
}