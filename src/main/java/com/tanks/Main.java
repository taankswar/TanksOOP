package com.tanks;

import com.tanks.battle.*;
import com.tanks.bot.*;
import com.tanks.engine.GameEngine;
import com.tanks.model.*;
import com.tanks.persistence.GameSaver;
import com.tanks.persistence.LoadedGame;
import com.tanks.replay.BattleRecord;
import com.tanks.replay.BattleRecords;
import com.tanks.replay.Replayer;
import com.tanks.tournament.*;
import com.tanks.view.BattleView;
import com.tanks.view.ConsoleView;
import com.tanks.view.TournamentView;

import java.nio.file.Path;
import java.util.List;
import java.util.Map;

/**
 * Точка входа с режимами запуска.
 */
public class Main {

    public static void main(String[] args) throws Exception {
        String mode = args.length > 0 ? args[0] : "play";
        switch (mode) {
            case "play" -> human();
            case "battle" -> battle(args);
            case "tournament" -> tournament(args, false);
            case "ptournament" -> tournament(args, true);
            case "save" -> save(args);
            case "load" -> load(args);
            case "replay" -> replay(args);
            default -> usage();
        }
    }

    private static void human() {
        Game game = Battles.standard1v1(42L, TankType.LIGHT, TankType.HEAVY);
        ConsoleView view = new ConsoleView(new GameEngine(game));
        view.start();
    }

    private static void battle(String[] a) throws Exception {
        long seed = Long.parseLong(a[1]);
        BotStrategy s1 = strategy(a[2]);
        BotStrategy s2 = strategy(a[3]);
        TankType t1 = a.length > 4 ? TankType.valueOf(a[4].toUpperCase()) : TankType.LIGHT;
        TankType t2 = a.length > 5 ? TankType.valueOf(a[5].toUpperCase()) : TankType.HEAVY;

        Game game = Battles.standard1v1(seed, t1, t2);
        BattleResult r = new BattleRunner().run(game,
                Map.of("T1", new Bot("T1", s1), "T2", new Bot("T2", s2)));
        BattleView.print(r);

        if (a.length > 6) {
            BattleRecords.save(BattleRecords.from(seed, t1, t2, r), Path.of(a[6]));
            System.out.println("Журнал сохранён: " + a[6]);
        }
    }

    private static void tournament(String[] a, boolean parallel) {
        long seed = a.length > 1 ? Long.parseLong(a[1]) : 100L;
        Tournament t = new Tournament(List.of(
                new Participant("Aggro", TankType.LIGHT, new AggressiveStrategy()),
                new Participant("Def", TankType.HEAVY, new DefensiveStrategy()),
                new Participant("Sniper", TankType.MEDIUM, new SniperStrategy())), seed);
        TournamentReport report = parallel ? new ParallelTournament(t, 4).run() : t.run();
        TournamentView.print(report.standings());
    }

    private static void save(String[] a) throws Exception {
        long seed = a.length > 2 ? Long.parseLong(a[2]) : 42L;
        Game game = Battles.standard1v1(seed, TankType.LIGHT, TankType.HEAVY);
        GameEngine engine = new GameEngine(game);
        // несколько ходов ботов, затем сохраняем середину партии
        Map<String, Bot> bots = Map.of(
                "T1", new Bot("T1", new AggressiveStrategy()),
                "T2", new Bot("T2", new DefensiveStrategy()));
        for (int i = 0; i < 10; i++) {
            Tank cur = engine.getCurrentTank();
            engine.executeTurn(cur.getId(), bots.get(cur.getId()).decideTurn(game));
            engine.nextTurn();
        }
        new GameSaver().save(game, engine, Path.of(a[1]));
        System.out.println("Состояние сохранено: " + a[1]);
    }

    private static void load(String[] a) throws Exception {
        LoadedGame loaded = new GameSaver().load(Path.of(a[1]));
        System.out.println("Состояние загружено, продолжаем за человека.");
        new ConsoleView(loaded.engine()).start();
    }

    private static void replay(String[] a) throws Exception {
        BattleRecord record = BattleRecords.load(Path.of(a[1]));
        BattleView.print(new Replayer().replay(record));
    }

    private static BotStrategy strategy(String name) {
        return switch (name.toLowerCase()) {
            case "agg" -> new AggressiveStrategy();
            case "def" -> new DefensiveStrategy();
            case "sniper" -> new SniperStrategy();
            default -> throw new IllegalArgumentException("Тактика: agg|def|sniper");
        };
    }

    private static void usage() {
        System.out.println("Режимы: play | battle <seed> <s1> <s2> [t1 t2] [file] | "
                + "tournament [seed] | ptournament [seed] | save <file> [seed] | load <file> | replay <file>");
    }
}