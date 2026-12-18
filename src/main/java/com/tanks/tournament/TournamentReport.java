package com.tanks.tournament;

import java.util.List;

/**
 * Итог турнира: все матчи и отсортированная таблица.
 */
public record TournamentReport(List<MatchResult> matches, List<Standing> standings) {
}