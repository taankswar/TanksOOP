package com.tanks.bot;

import com.tanks.model.*;

/**
 * Оборонительная тактика: занять укрытие, держать лоб к врагу,
 * стрелять только с укрытия или по близкой цели.
 */
public class DefensiveStrategy extends AbstractBotStrategy {

    @Override
    public TurnAction decideTurn(Tank self, Game game) {
        Tank enemy = nearestEnemy(self, game);
        boolean onCover = game.isTankOnCover(self);

        // 1. Стреляем при любой видимости
        if (canShootNow(self, game)) {
            return new ShootAction();
        }

        // 2. Не на укрытии — ищем ближайшее и едем туда
        if (!onCover) {
            Position cover = nearestFreeCover(self, game);
            if (cover != null) {
                TurnAction action = advance(self, cover, game);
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