package com.tanks.persistence;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.SerializationFeature;
import com.tanks.engine.GameEngine;
import com.tanks.model.*;

import java.io.IOException;
import java.nio.file.Path;
import java.util.List;

/**
 * Сохранение и загрузка состояния партии в JSON (Jackson).
 */
public class GameSaver {

    private final ObjectMapper mapper = new ObjectMapper()
            .enable(SerializationFeature.INDENT_OUTPUT);

    /**
     * Строит снапшот партии.
     *
     * @param game      партия
     * @param turnIndex индекс хода движка
     * @return снапшот
     */
    public GameSnapshot snapshot(Game game, int turnIndex) {
        Board board = game.getBoard();
        int[][] grid = new int[board.getHeight()][board.getWidth()];
        for (int y = 0; y < board.getHeight(); y++) {
            for (int x = 0; x < board.getWidth(); x++) {
                grid[y][x] = board.getCell(x, y);
            }
        }

        List<TankSnapshot> tanks = game.getTanks().stream()
                .map(t -> new TankSnapshot(
                        TankFactory.typeOf(t),
                        t.getId(),
                        t.getPosition().x(),
                        t.getPosition().y(),
                        t.getFacing(),
                        t.getCurrentHp(),
                        t.getCurrentAmmo()))
                .toList();

        return new GameSnapshot(game.getSeed(), board.getWidth(), board.getHeight(),
                grid, tanks, turnIndex);
    }

    /**
     * Сохраняет партию в JSON-файл.
     *
     * @param game   партия
     * @param engine движок (для индекса хода)
     * @param file   путь к файлу
     * @throws IOException при ошибке записи
     */
    public void save(Game game, GameEngine engine, Path file) throws IOException {
        mapper.writeValue(file.toFile(), snapshot(game, engine.getCurrentTurnIndex()));
    }

    /**
     * Загружает партию из JSON-файла.
     *
     * @param file путь к файлу
     * @return восстановленная партия и движок
     * @throws IOException при ошибке чтения
     */
    public LoadedGame load(Path file) throws IOException {
        GameSnapshot s = mapper.readValue(file.toFile(), GameSnapshot.class);

        Game game = new Game(s.seed(), s.width(), s.height());
        // Перезаписываем сетку сохранённой (включая очищенные стартовые клетки)
        for (int y = 0; y < s.height(); y++) {
            for (int x = 0; x < s.width(); x++) {
                game.getBoard().setCell(x, y, s.grid()[y][x]);
            }
        }

        for (TankSnapshot ts : s.tanks()) {
            Tank tank = TankFactory.create(ts.type(), ts.id(),
                    new Position(ts.x(), ts.y()), ts.facing());
            tank.restoreState(ts.hp(), ts.ammo());
            game.restoreTank(tank);
        }

        GameEngine engine = new GameEngine(game, s.currentTurnIndex());
        return new LoadedGame(game, engine);
    }
}