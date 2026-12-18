package com.tanks.replay;

import com.tanks.battle.*;
import com.tanks.bot.*;
import com.tanks.model.TankType;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.io.IOException;
import java.nio.file.Path;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;

class ReplayTest {

    @TempDir
    Path temp;

    private Map<String, Bot> bots(BotStrategy s1, BotStrategy s2) {
        return Map.of("T1", new Bot("T1", s1), "T2", new Bot("T2", s2));
    }

    @Test
    void replayEqualsOriginal() {
        long seed = 7L;
        BattleResult original = new BattleRunner().run(
                Battles.standard1v1(seed, TankType.MEDIUM, TankType.MEDIUM),
                bots(new AggressiveStrategy(), new SniperStrategy()));

        BattleRecord record = BattleRecords.from(seed, TankType.MEDIUM, TankType.MEDIUM, original);
        BattleResult replayed = new Replayer().replay(record);

        assertEquals(original, replayed, "Повтор должен быть идентичен оригиналу");
    }

    @Test
    void saveLoadRecordThenReplay() throws IOException {
        long seed = 42L;
        BattleResult original = new BattleRunner().run(
                Battles.standard1v1(seed, TankType.LIGHT, TankType.HEAVY),
                bots(new AggressiveStrategy(), new DefensiveStrategy()));

        BattleRecord record = BattleRecords.from(seed, TankType.LIGHT, TankType.HEAVY, original);
        Path file = temp.resolve("battle.json");
        BattleRecords.save(record, file);
        BattleRecord loaded = BattleRecords.load(file);

        BattleResult replayed = new Replayer().replay(loaded);
        assertEquals(original, replayed);
    }

    @Test
    void replayOfDrawEqualsOriginal() {
        long seed = 42L;
        BattleResult original = new BattleRunner(6).run(
                Battles.standard1v1(seed, TankType.HEAVY, TankType.HEAVY),
                bots(new DefensiveStrategy(), new DefensiveStrategy()));
        assertTrue(original.isDraw());

        BattleRecord record = BattleRecords.from(seed, TankType.HEAVY, TankType.HEAVY, original);
        BattleResult replayed = new Replayer().replay(record);
        assertEquals(original, replayed);
    }

    @Test
    void replayIsDeterministicAcrossRuns() {
        long seed = 7L;
        BattleResult original = new BattleRunner().run(
                Battles.standard1v1(seed, TankType.MEDIUM, TankType.MEDIUM),
                bots(new AggressiveStrategy(), new SniperStrategy()));
        BattleRecord record = BattleRecords.from(seed, TankType.MEDIUM, TankType.MEDIUM, original);

        assertEquals(new Replayer().replay(record), new Replayer().replay(record));
    }
}