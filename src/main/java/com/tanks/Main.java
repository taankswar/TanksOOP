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
import java.util.Scanner;

/**
 * Точка входа. Без аргументов — интерактивное меню;
 * с аргументами — прямой запуск режима (для mvn exec).
 */
public class Main {

    private static final Scanner IN = new Scanner(System.in);

    public static void main(String[] args) {
        if (args.length > 0) {
            dispatch(args);
            return;
        }
        menu();
    }

    // ---------- Меню ----------

    private static void menu() {
        while (true) {
            System.out.println();
            System.out.println("======== ТАНКИ ========");
            System.out.println("1) Играть за человека");
            System.out.println("2) Бой ботов");
            System.out.println("3) Турнир");
            System.out.println("4) Параллельный турнир");
            System.out.println("5) Сохранить состояние");
            System.out.println("6) Загрузить состояние");
            //System.out.println("7) Повтор боя из журнала");
            System.out.println("0) Выход");
            String choice = ask("Выбор");

            try {
                switch (choice) {
                    case "1" -> { human(); return; }              // после партии выходим
                    case "2" -> battleMenu();
                    case "3" -> tournamentMenu(false);
                    case "4" -> tournamentMenu(true);
                    case "5" -> saveMenu();
                    case "6" -> { loadMenu(); return; }           // после загрузки выходим
                    case "7" -> replayMenu();
                    case "0" -> { System.out.println("Выход..."); return; }
                    default -> System.out.println("Неверный пункт.");
                }
            } catch (Exception e) {
                System.out.println("Ошибка: " + e.getMessage());
            }
        }
    }

    private static void battleMenu() throws Exception {
        long seed = askLong("Seed", 42);
        BotStrategy s1 = strategy(ask("Тактика T1 (agg/def/sniper)", "agg"));
        BotStrategy s2 = strategy(ask("Тактика T2 (agg/def/sniper)", "def"));
        TankType t1 = type(ask("Тип T1 (LIGHT/MEDIUM/HEAVY)", "LIGHT"));
        TankType t2 = type(ask("Тип T2 (LIGHT/MEDIUM/HEAVY)", "HEAVY"));
        String file = ask("Файл журнала (пусто = не сохранять)", "");
        battle(seed, s1, s2, t1, t2, file.isEmpty() ? null : Path.of(file));
    }

    private static void tournamentMenu(boolean parallel) {
        long seed = askLong("Base seed", 1);
        tournament(seed, parallel);
    }

    private static void saveMenu() throws Exception {
        String file = ask("Файл состояния", "state.json");
        long seed = askLong("Seed", 42);
        save(Path.of(file), seed);
    }

    private static void loadMenu() throws Exception {
        String file = ask("Файл состояния", "state.json");
        load(Path.of(file));
    }

    private static void replayMenu() throws Exception {
        String file = ask("Файл журнала", "battle.json");
        replay(Path.of(file));
    }

    // ---------- Режимы ----------

    private static void human() {
        Game game = Battles.standard1v1(42L, TankType.LIGHT, TankType.HEAVY);
        new ConsoleView(new GameEngine(game)).start();
    }

    private static void battle(long seed, BotStrategy s1, BotStrategy s2,
                               TankType t1, TankType t2, Path recordFile) throws Exception {
        Game game = Battles.standard1v1(seed, t1, t2);
        BattleResult r = new BattleRunner().run(game,
                Map.of("T1", new Bot("T1", s1), "T2", new Bot("T2", s2)));
        BattleView.print(r);
        if (recordFile != null) {
            BattleRecords.save(BattleRecords.from(seed, t1, t2, r), recordFile);
            System.out.println("Журнал сохранён: " + recordFile);
        }
    }

    private static void tournament(long seed, boolean parallel) {
        Tournament t = new Tournament(List.of(
                new Participant("Aggro", TankType.LIGHT, new AggressiveStrategy()),
                new Participant("Def", TankType.HEAVY, new DefensiveStrategy()),
                new Participant("Sniper", TankType.MEDIUM, new SniperStrategy())), seed);
        TournamentReport report = parallel ? new ParallelTournament(t, 4).run() : t.run();
        TournamentView.print(report.standings());
    }

    private static void save(Path file, long seed) throws Exception {
        Game game = Battles.standard1v1(seed, TankType.LIGHT, TankType.HEAVY);
        GameEngine engine = new GameEngine(game);
        Map<String, Bot> bots = Map.of(
                "T1", new Bot("T1", new AggressiveStrategy()),
                "T2", new Bot("T2", new DefensiveStrategy()));
        for (int i = 0; i < 10; i++) {
            Tank cur = engine.getCurrentTank();
            engine.executeTurn(cur.getId(), bots.get(cur.getId()).decideTurn(game));
            engine.nextTurn();
        }
        new GameSaver().save(game, engine, file);
        System.out.println("Состояние сохранено: " + file);
    }

    private static void load(Path file) throws Exception {
        LoadedGame loaded = new GameSaver().load(file);
        System.out.println("Состояние загружено, продолжаем за человека.");
        new ConsoleView(loaded.engine()).start();
    }

    private static void replay(Path file) throws Exception {
        BattleRecord record = BattleRecords.load(file);
        BattleView.print(new Replayer().replay(record));
    }

    // ---------- Совместимость с аргументами ----------

    private static void dispatch(String[] a) {
        try {
            switch (a[0]) {
                case "play" -> human();
                case "battle" -> battle(Long.parseLong(a[1]), strategy(a[2]), strategy(a[3]),
                        a.length > 4 ? type(a[4]) : TankType.LIGHT,
                        a.length > 5 ? type(a[5]) : TankType.HEAVY,
                        a.length > 6 ? Path.of(a[6]) : null);
                case "tournament" -> tournament(a.length > 1 ? Long.parseLong(a[1]) : 1L, false);
                case "ptournament" -> tournament(a.length > 1 ? Long.parseLong(a[1]) : 1L, true);
                case "save" -> save(Path.of(a[1]), a.length > 2 ? Long.parseLong(a[2]) : 42L);
                case "load" -> load(Path.of(a[1]));
                case "replay" -> replay(Path.of(a[1]));
                default -> usage();
            }
        } catch (Exception e) {
            System.out.println("Ошибка: " + e.getMessage());
            usage();
        }
    }

    // ---------- Вспомогательные ----------

    private static String ask(String prompt) {
        System.out.print(prompt + ": ");
        return IN.nextLine().trim();
    }

    private static String ask(String prompt, String def) {
        System.out.print(prompt + " [" + def + "]: ");
        String s = IN.nextLine().trim();
        return s.isEmpty() ? def : s;
    }

    private static long askLong(String prompt, long def) {
        String s = ask(prompt, String.valueOf(def));
        return Long.parseLong(s);
    }

    private static BotStrategy strategy(String name) {
        return switch (name.toLowerCase()) {
            case "agg" -> new AggressiveStrategy();
            case "def" -> new DefensiveStrategy();
            case "sniper" -> new SniperStrategy();
            default -> throw new IllegalArgumentException("Тактика: agg|def|sniper");
        };
    }

    private static TankType type(String name) {
        return TankType.valueOf(name.toUpperCase());
    }

    private static void usage() {
        System.out.println("Режимы: play | battle <seed> <s1> <s2> [t1 t2] [file] | "
                + "tournament [seed] | ptournament [seed] | save <file> [seed] | load <file> | replay <file>");
    }
}