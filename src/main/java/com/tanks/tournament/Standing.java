package com.tanks.tournament;

/**
 * Строка турнирной таблицы.
 */
public record Standing(String name, int wins, int draws, int losses, int points) {
}