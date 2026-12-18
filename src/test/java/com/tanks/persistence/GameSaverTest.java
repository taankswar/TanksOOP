package com.tanks.persistence;

import com.tanks.battle.Battles;
import com.tanks.engine.GameEngine;
import com.tanks.model.*;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Arrays;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class GameSaverTest {

    @TempDir
    Path temp;

    private final GameSaver saver = new GameSaver();

    @Test
    void roundTripPreservesEverything() throws IOException {
        Game game = Battles.standard1v1(42L, TankType.LIGHT, TankType.HEAVY);
        GameEngine engine = new GameEngine(game);

        // Меняем состояние: повреждаем T1, ставим на укрытие, поворачиваем
        Tank t1 = game.findTank("T1");
        t1.receiveShot(999, 30, ArmorZone.REAR, 1.0); // 100 -> 70
        game.getBoard().setCell(3, 2, Board.COVER);
        t1.updateState(new Position(3, 2), Direction.DOWN);
        engine.nextTurn(); // индекс 1

        Path file = temp.resolve("save.json");
        saver.save(game, engine, file);
        LoadedGame loaded = saver.load(file);

        GameSnapshot a = saver.snapshot(game, engine.getCurrentTurnIndex());
        GameSnapshot b = saver.snapshot(loaded.game(), loaded.engine().getCurrentTurnIndex());

        assertEquals(a.seed(), b.seed());
        assertEquals(a.width(), b.width());
        assertEquals(a.height(), b.height());
        assertEquals(a.currentTurnIndex(), b.currentTurnIndex());
        assertTrue(Arrays.deepEquals(a.grid(), b.grid()), "Сетка должна совпадать");
        assertEquals(a.tanks(), b.tanks(), "Танки должны совпадать");
    }

    @Test
    void loadedGameCanContinue() throws IOException {
        Game game = Battles.standard1v1(42L, TankType.LIGHT, TankType.HEAVY);
        GameEngine engine = new GameEngine(game);
        Path file = temp.resolve("save.json");
        saver.save(game, engine, file);

        LoadedGame loaded = saver.load(file);
        // T2 жив — поворот должен выполниться без исключений
        List<GameEvent> events = loaded.engine().executeTurn("T2", new RotateAction(Direction.UP));
        assertFalse(events.isEmpty());
        assertInstanceOf(RotateEvent.class, events.get(0));
    }

    @Test
    void saveProducesReadableJson() throws IOException {
        Game game = Battles.standard1v1(42L, TankType.LIGHT, TankType.HEAVY);
        Path file = temp.resolve("save.json");
        saver.save(game, new GameEngine(game), file);

        String json = Files.readString(file);
        assertTrue(json.contains("\"seed\""));
        assertTrue(json.contains("42"));
        assertTrue(json.contains("\"tanks\""));
    }

    @Test
    void loadMissingFileThrows() {
        assertThrows(IOException.class, () -> saver.load(temp.resolve("nope.json")));
    }

    @Test
    void restoreStateValidatesBounds() {
        Tank tank = new LightTank("X", new Position(0, 0), Direction.UP);
        assertThrows(IllegalArgumentException.class, () -> tank.restoreState(-1, 5));
        assertThrows(IllegalArgumentException.class, () -> tank.restoreState(999, 5));
        assertThrows(IllegalArgumentException.class, () -> tank.restoreState(50, -1));
    }

    @Test
    void typeOfMapsCorrectly() {
        assertEquals(TankType.LIGHT, TankFactory.typeOf(new LightTank("a", new Position(0, 0), Direction.UP)));
        assertEquals(TankType.MEDIUM, TankFactory.typeOf(new MediumTank("b", new Position(0, 0), Direction.UP)));
        assertEquals(TankType.HEAVY, TankFactory.typeOf(new HeavyTank("c", new Position(0, 0), Direction.UP)));
    }
}