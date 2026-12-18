package com.tanks.tournament;

/**
 * Результат матча.
 *
 * @param first  имя первого участника
 * @param second имя второго участника
 * @param seed   зерно карты
 * @param winner имя победителя или null при ничьей
 */
public record MatchResult(String first, String second, long seed, String winner) {
}

