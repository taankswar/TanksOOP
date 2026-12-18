package com.tanks.bot;

import com.tanks.model.*;

/**
 * Снайперская тактика: выровняться с врагом по линии и бить издалека.
 * При сближении врага ближе 4 клеток — отходит.
 */
public class SniperStrategy extends AbstractBotStrategy {

    private static final int MIN_DISTANCE = 4;

    @Override
    public TurnAction decideTurn(Tank self, Game game) {
        // 1. Цель на линии — стреляем с любой дистанции
        if (canShootNow(self, game)) {
            return new ShootAction();
        }

        Tank enemy = nearestEnemy(self, game);
        if (enemy == null) {
            return new PassAction();
        }

        // 2. Выровнены — довернуться к цели
        if (aligned(self, enemy) && self.canShoot()) {
            Direction aim = axisDirection(self.getPosition(), enemy.getPosition());
            if (visibleAfterTurn(self, enemy, aim, game)) {
                return self.getFacing() == aim
                        ? new ShootAction()
                        : new RotateAction(aim);
            }
        }

        // 3. Враг слишком близко — отходим
        int dist = distance(self.getPosition(), enemy.getPosition());
        if (dist < MIN_DISTANCE) {
            // Зеркальная точка «от врага» — отходим с обходом препятствий
            Position away = new Position(
                    2 * self.getPosition().x() - enemy.getPosition().x(),
                    2 * self.getPosition().y() - enemy.getPosition().y());
            TurnAction retreat = advance(self, away, game);
            if (!(retreat instanceof PassAction)) {
                return retreat;
            }
        }

        // 4. Выравниваемся/сближаемся с обходом препятствий и без перелёта
        return advance(self, enemy.getPosition(), game);
    }
}