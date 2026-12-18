package com.tanks.bot;

import com.tanks.model.*;

/**
 * Оборонительная тактика: занять укрытие, держать лоб к врагу,
 * стрелять только с укрытия или по близкой цели.
 */
public class DefensiveStrategy extends AbstractBotStrategy {

    private static final int CLOSE_DISTANCE = 6;

    @Override
    public TurnAction decideTurn(Tank self, Game game) {
        Tank enemy = nearestEnemy(self, game);
        boolean onCover = game.isTankOnCover(self);

        // 1. Стреляем с укрытия или по близкому врагу
        if (canShootNow(self, game)) {
            boolean close = enemy != null
                    && distance(self.getPosition(), enemy.getPosition()) <= CLOSE_DISTANCE;
            if (onCover || close) {
                return new ShootAction();
            }
        }

        // 2. Не на укрытии — ищем ближайшее и едем туда
        if (!onCover) {
            Position cover = nearestFreeCover(self, game);
            if (cover != null) {
                Direction dir = directionTowards(self.getPosition(), cover);
                TurnAction action = turnOrMove(self, dir, self.getStats().mobility(), game);
                if (!(action instanceof PassAction)) {
                    return action;
                }
            }
        }

        // 3. Держим лоб к ближайшему врагу (принимать удар в толстую броню)
        if (enemy != null) {
            Direction toEnemy = directionTowards(self.getPosition(), enemy.getPosition());
            if (toEnemy != null && self.getFacing() != toEnemy) {
                return new RotateAction(toEnemy);
            }
        }

        return new PassAction();
    }
}