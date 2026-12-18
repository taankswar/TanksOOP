package com.tanks.tournament;

/**
 * Запланированный матч: кто с кем играет и на каком seed.
 */
public record Match(Participant first, Participant second, long seed) {
}