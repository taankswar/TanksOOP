package com.tanks.view;

import com.tanks.battle.BattleResult;
import com.tanks.model.*;

/**
 * Печать журнала боя и итога (слой вывода).
 */
public final class BattleView {

    private BattleView() {
    }

    public static void print(BattleResult r) {
        for (GameEvent e : r.events()) printEvent(e);
        System.out.println("Победитель: " + (r.winnerId() == null ? "ничья" : r.winnerId()));
        System.out.println("Ходов: " + r.turnsPlayed());
    }

    private static void printEvent(GameEvent e) {
        if (e instanceof MoveEvent m) {
            System.out.println(m.tankId() + " переместился " + m.from() + " -> " + m.to());
        } else if (e instanceof RotateEvent m) {
            System.out.println(m.tankId() + " повернулся " + m.oldFacing() + " -> " + m.newFacing());
        } else if (e instanceof ShootEvent m) {
            System.out.println(m.shooterId() + " -> " + m.targetId() + " " + m.hitZone()
                    + (m.penetrated() ? " пробил, урон " + m.damage() : " НЕ пробил"));
        } else if (e instanceof TankDestroyedEvent m) {
            System.out.println(m.tankId() + " УНИЧТОЖЕН");
        } else if (e instanceof GameOverEvent m) {
            System.out.println("Игра окончена. Победитель: " + m.winnerId());
        }
    }
}