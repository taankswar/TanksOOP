package com.tanks.bot;

import com.tanks.model.*;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

/**
 * Базовый класс стратегий с общими вспомогательными методами.
 * Наследники реализуют конкретную тактику.
 */
public abstract class AbstractBotStrategy implements BotStrategy {

    /**
     * Живые враги, отсортированные по id (детерминированный порядок).
     */
    protected List<Tank> enemies(Tank self, Game game) {
        return game.getTanks().stream()
                .filter(t -> !t.getId().equals(self.getId()))
                .filter(t -> !t.isDestroyed())
                .sorted(Comparator.comparing(Tank::getId))
                .toList();
    }

    /**
     * Ближайший враг по манхэттенскому расстоянию.
     * При равенстве расстояний выбирается меньший id (детерминизм).
     */
    protected Tank nearestEnemy(Tank self, Game game) {
        return enemies(self, game).stream()
                .min(Comparator.comparingInt(
                                (Tank t) -> distance(self.getPosition(), t.getPosition()))
                        .thenComparing(Tank::getId))
                .orElse(null);
    }

    /** Манхэттенское расстояние. */
    protected int distance(Position a, Position b) {
        return Math.abs(a.x() - b.x()) + Math.abs(a.y() - b.y());
    }

    /** Танки на одной линии (строка или столбец)? */
    protected boolean aligned(Tank a, Tank b) {
        return a.getPosition().x() == b.getPosition().x()
                || a.getPosition().y() == b.getPosition().y();
    }

    /** Направление строго по оси от a к b (вызывать только для выровненных танков). */
    protected Direction axisDirection(Position from, Position to) {
        if (from.x() == to.x()) {
            return to.y() > from.y() ? Direction.DOWN : Direction.UP;
        }
        return to.x() > from.x() ? Direction.RIGHT : Direction.LEFT;
    }

    /** Направление к цели по большей дельте (при равенстве — сначала горизонталь). */
    protected Direction directionTowards(Position from, Position to) {
        int dx = to.x() - from.x();
        int dy = to.y() - from.y();
        if (dx == 0 && dy == 0) return null;
        if (Math.abs(dx) >= Math.abs(dy)) {
            return dx > 0 ? Direction.RIGHT : Direction.LEFT;
        }
        return dy > 0 ? Direction.DOWN : Direction.UP;
    }

    /** Может ли танк прямо сейчас выстрелить и попасть? */
    protected boolean canShootNow(Tank self, Game game) {
        return self.canShoot() && game.checkLineOfSight(self) != null;
    }

    /** Видим ли конкретного врага, если повернуться в его сторону? */
    protected boolean visibleAfterTurn(Tank self, Tank enemy, Direction aim, Game game) {
        Tank seen = game.lineOfSight(self.getPosition(), aim);
        return seen != null && seen.getId().equals(enemy.getId());
    }

    /**
     * Повернуться в направлении и ехать, либо пропуск.
     * За один ход — одно действие: сначала поворот, на следующем ходу движение.
     * Количество шагов ограничено проходимыми клетками — ход всегда допустим.
     */
    protected TurnAction turnOrMove(Tank self, Direction dir, int steps, Game game) {
        if (dir == null || steps <= 0 || self.isDestroyed()) {
            return new PassAction();
        }
        if (self.getFacing() != dir) {
            return new RotateAction(dir);
        }
        int passable = game.maxPassableCells(
                self.getPosition(), dir,
                Math.min(steps, self.getStats().mobility()));
        if (passable <= 0) {
            return new PassAction();
        }
        return new MoveAction(passable);
    }

    /** Ближайшая свободная клетка укрытия или null. */
    protected Position nearestFreeCover(Tank self, Game game) {
        Board board = game.getBoard();
        List<Position> covers = new ArrayList<>();
        for (int y = 0; y < board.getHeight(); y++) {
            for (int x = 0; x < board.getWidth(); x++) {
                Position p = new Position(x, y);
                if (board.getCell(x, y) == Board.COVER && !game.isTankAt(p)) {
                    covers.add(p);
                }
            }
        }
        return covers.stream()
                .min(Comparator.comparingInt(
                                (Position p) -> distance(self.getPosition(), p))
                        .thenComparingInt(Position::x)
                        .thenComparingInt(Position::y))
                .orElse(null);
    }

    /** Дельта до цели по оси направления — чтобы не перелетать нужную строку/столбец. */
    protected int axisDelta(Direction d, Position from, Position to) {
        return (d == Direction.LEFT || d == Direction.RIGHT)
                ? Math.abs(to.x() - from.x())
                : Math.abs(to.y() - from.y());
    }

    /** Запасное направление: перпендикулярная ось к цели (обход препятствия). */
    protected Direction secondaryTowards(Position from, Position to) {
        int dx = to.x() - from.x();
        int dy = to.y() - from.y();
        if (dx == 0 && dy == 0) return null;
        if (Math.abs(dx) >= Math.abs(dy)) {
            return dy > 0 ? Direction.DOWN : Direction.UP;
        }
        return dx > 0 ? Direction.RIGHT : Direction.LEFT;
    }

    /**
     * Идти к цели с обходом препятствий и без перелёта нужной оси.
     * Пробует основное направление, затем перпендикулярное, затем любое свободное.
     * Шаги ограничены дельтой по оси движения, поэтому танк не перелетает цель.
     */
    protected TurnAction advance(Tank self, Position target, Game game) {
        Direction primary = directionTowards(self.getPosition(), target);
        Direction secondary = secondaryTowards(self.getPosition(), target);
        Direction[] tries = {primary, secondary, Direction.UP, Direction.DOWN, Direction.LEFT, Direction.RIGHT};
        for (Direction d : tries) {
            if (d == null) continue;
            int steps = Math.min(self.getStats().mobility(), axisDelta(d, self.getPosition(), target));
            if (steps > 0 && game.maxPassableCells(self.getPosition(), d, steps) > 0) {
                return turnOrMove(self, d, steps, game);
            }
        }
        return new PassAction();
    }
}