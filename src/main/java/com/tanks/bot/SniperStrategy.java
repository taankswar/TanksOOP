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
            Direction away = directionTowards(enemy.getPosition(), self.getPosition());
            TurnAction retreat = turnOrMove(self, away, self.getStats().mobility(), game);
            if (!(retreat instanceof PassAction)) {
                return retreat;
            }
        }

        // 4. Выравниваемся по оси с меньшей дельтой (быстрее выйти на линию)
        int dx = enemy.getPosition().x() - self.getPosition().x();
        int dy = enemy.getPosition().y() - self.getPosition().y();

        Direction alignDir;
        int steps;
        if (Math.abs(dx) <= Math.abs(dy) && dx != 0) {
            alignDir = dx > 0 ? Direction.RIGHT : Direction.LEFT;
            steps = Math.abs(dx);
        } else if (dy != 0) {
            alignDir = dy > 0 ? Direction.DOWN : Direction.UP;
            steps = Math.abs(dy);
        } else {
            // Уже на одной вертикали, но линия заблокирована — сдвинемся на клетку
            alignDir = Direction.RIGHT;
            steps = 1;
        }
        return turnOrMove(self, alignDir, steps, game);
    }
}