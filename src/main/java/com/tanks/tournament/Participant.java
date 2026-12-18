package com.tanks.tournament;

import com.tanks.bot.BotStrategy;
import com.tanks.model.TankType;

/**
 * Участник турнира: имя, тип техники и тактика.
 */
public record Participant(String name, TankType type, BotStrategy strategy) {
}