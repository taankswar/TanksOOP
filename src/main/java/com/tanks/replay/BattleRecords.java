package com.tanks.replay;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.SerializationFeature;
import com.tanks.battle.BattleResult;
import com.tanks.model.TankType;

import java.io.IOException;
import java.nio.file.Path;
import java.util.List;

/**
 * Сохранение и загрузка записи боя в JSON.
 */
public final class BattleRecords {

    private static final ObjectMapper MAPPER = new ObjectMapper()
            .enable(SerializationFeature.INDENT_OUTPUT);

    private BattleRecords() {
    }

    /**
     * Собирает запись боя из результата.
     */
    public static BattleRecord from(long seed, TankType first, TankType second, BattleResult result) {
        List<TurnDto> moves = result.moves().stream().map(TurnDto::from).toList();
        return new BattleRecord(seed, first, second, moves);
    }

    /**
     * Сохраняет запись боя в файл.
     */
    public static void save(BattleRecord record, Path file) throws IOException {
        MAPPER.writeValue(file.toFile(), record);
    }

    /**
     * Загружает запись боя из файла.
     */
    public static BattleRecord load(Path file) throws IOException {
        return MAPPER.readValue(file.toFile(), BattleRecord.class);
    }
}