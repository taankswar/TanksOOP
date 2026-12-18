package com.tanks.view;

import com.tanks.tournament.Standing;

import java.util.List;

/**
 * Печать турнирной таблицы в консоль (слой вывода).
 */
public final class TournamentView {

    private TournamentView() {
    }

    /**
     * Печатает таблицу результатов.
     */
    public static void print(List<Standing> standings) {
        System.out.println("=== ТУРНИРНАЯ ТАБЛИЦА ===");
        System.out.printf("%-12s %4s %4s %4s %6s%n", "Участник", "В", "Н", "П", "Очки");
        for (Standing s : standings) {
            System.out.printf("%-12s %4d %4d %4d %6d%n",
                    s.name(), s.wins(), s.draws(), s.losses(), s.points());
        }
    }
}