package com.tanks.model;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class TankTest {

    @Test
    void testFrontalHit_NoPenetration() {
        // Легкий танк (пробитие 40) стреляет в лоб среднего (броня 50).
        // 40 < 50 — пробития нет, урон 0.
        Tank shooter = new LightTank("light", new Position(0, 0), Direction.RIGHT);
        Tank target = new MediumTank("medium", new Position(5, 5), Direction.RIGHT);

        int damage = target.receiveShot(
                shooter.getStats().gunPenetration(),
                shooter.getStats().gunDamage(),
                ArmorZone.FRONT,
                1.0 // модификатор брони: 1.0 = без усиления
        );

        assertEquals(0, damage);                 // не пробил
        assertEquals(140, target.getCurrentHp()); // HP не изменился
    }

    @Test
    void testRearHit_Penetration() {
        // Легкий танк (пробитие 40, урон 25) стреляет в корму среднего (броня 20).
        // 40 > 20 — пробитие есть, урон 25.
        Tank shooter = new LightTank("light", new Position(0, 0), Direction.RIGHT);
        Tank target = new MediumTank("medium", new Position(5, 5), Direction.LEFT);

        int damage = target.receiveShot(
                shooter.getStats().gunPenetration(),
                shooter.getStats().gunDamage(),
                ArmorZone.REAR,
                1.0
        );

        assertEquals(25, damage);                // урон прошел
        assertEquals(115, target.getCurrentHp()); // 140 - 25
    }

    @Test
    void testArmorEqualsPenetration_NoDamage() {
        // Броня равна пробитию -> урон не проходит (armor >= penetration).
        Tank target = new MediumTank("medium", new Position(5, 5), Direction.RIGHT);

        int damage = target.receiveShot(50, 35, ArmorZone.FRONT, 1.0);

        assertEquals(0, damage);
        assertEquals(140, target.getCurrentHp());
    }

    @Test
    void testTankDestruction() {
        Tank target = new LightTank("light", new Position(5, 5), Direction.RIGHT);

        // Наносим урон, превышающий HP (100).
        target.receiveShot(100, 200, ArmorZone.REAR, 1.0);

        assertTrue(target.isDestroyed());
        assertEquals(0, target.getCurrentHp());
    }

    @Test
    void testCannotShootWhenDestroyed() {
        Tank target = new LightTank("light", new Position(5, 5), Direction.RIGHT);

        // Сначала уничтожаем танк.
        target.receiveShot(100, 200, ArmorZone.REAR, 1.0);

        // Повторный выстрел по уничтоженному танку должен выбросить исключение.
        assertThrows(IllegalStateException.class, () ->
                target.receiveShot(40, 25, ArmorZone.FRONT, 1.0)
        );
    }

    @Test
    void testSpendAmmo() {
        Tank tank = new LightTank("light", new Position(5, 5), Direction.RIGHT);

        assertEquals(12, tank.getCurrentAmmo()); // maxAmmo у LightTank = 12
        tank.spendAmmo();
        assertEquals(11, tank.getCurrentAmmo());
    }

    @Test
    void testUpdateState() {
        Tank tank = new LightTank("light", new Position(5, 5), Direction.RIGHT);
        Position newPos = new Position(8, 5);

        tank.updateState(newPos, Direction.UP);

        assertEquals(newPos, tank.getPosition());
        assertEquals(Direction.UP, tank.getFacing());
    }
}