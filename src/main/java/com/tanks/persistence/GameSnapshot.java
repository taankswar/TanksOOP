package com.tanks.persistence;

import java.util.List;

/**
 * Полный снапшот партии для сохранения в JSON.
 *
 * @param seed             зерно карты
 * @param width            ширина поля
 * @param height           высота поля
 * @param grid             полная сетка поля
 * @param tanks            снапшоты танков
 * @param currentTurnIndex индекс хода движка
 */
public record GameSnapshot(
        long seed,
        int width,
        int height,
        int[][] grid,
        List<TankSnapshot> tanks,
        int currentTurnIndex
) {
}