package com.tanks.bot;

import com.tanks.model.*;

/**
 * Агрессивная тактика: сблизиться с ближайшим врагом и стрелять.
 * Стреляет при любой возможности, иначе едет к врагу.
 */
public class AggressiveStrategy extends AbstractBotStrategy {

    @Override
    public TurnAction decideTurn(Tank self, Game game) {
        // 1. Можем стрелять прямо сейчас — стреляем
        if (canShootNow(self, game)) {
            return new ShootAction();
        }

        Tank enemy = nearestEnemy(self, game);
        if (enemy == null) {
            return new PassAction();
        }

        // 2. Выровнены с врагом и он видим — повернуться и стрелять
        if (aligned(self, enemy) && self.canShoot()) {
            Direction aim = axisDirection(self.getPosition(), enemy.getPosition());
            if (visibleAfterTurn(self, enemy, aim, game)) {
                return self.getFacing() == aim
                        ? new ShootAction()
                        : new RotateAction(aim);
            }
        }

        // 3. Едем к врагу
        Direction dir = directionTowards(self.getPosition(), enemy.getPosition());
        return turnOrMove(self, dir, self.getStats().mobility(), game);
    }
}