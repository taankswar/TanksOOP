package com.tanks.tournament;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.*;

/**
 * Параллельный турнир: каждый матч — независимая задача в пуле потоков.
 * Результат идентичен последовательному, потому что матчи изолированы
 * (свой Game, свой seed, нет общего изменяемого состояния), а результаты
 * собираются в порядке расписания, а не в порядке завершения.
 */
public class ParallelTournament {

    private final Tournament tournament;
    private final int threads;

    public ParallelTournament(Tournament tournament, int threads) {
        this.tournament = tournament;
        this.threads = threads;
    }

    /**
     * Прогоняет турнир параллельно.
     */
    public TournamentReport run() {
        ExecutorService pool = Executors.newFixedThreadPool(threads);
        try {
            List<Future<MatchResult>> futures = tournament.fixtures().stream()
                    .map(m -> pool.submit(() -> tournament.play(m)))
                    .toList();

            // Собираем в порядке расписания -> детерминированный порядок
            List<MatchResult> matches = new ArrayList<>();
            for (Future<MatchResult> f : futures) {
                matches.add(f.get());
            }
            return new TournamentReport(matches, tournament.standings(matches));
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            throw new RuntimeException(e);
        } catch (ExecutionException e) {
            throw new RuntimeException(e.getCause());
        } finally {
            pool.shutdown();
        }
    }
}