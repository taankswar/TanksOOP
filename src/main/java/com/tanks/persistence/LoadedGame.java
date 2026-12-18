package com.tanks.persistence;

import com.tanks.engine.GameEngine;
import com.tanks.model.Game;

/**
 * Результат загрузки: восстановленная партия и движок с нужным индексом хода.
 */
public record LoadedGame(Game game, GameEngine engine) {
}