package com.tanks.tournament;

import com.tanks.battle.BattleResult;
import com.tanks.battle.BattleRunner;
import com.tanks.battle.Battles;
import com.tanks.bot.Bot;
import com.tanks.model.Game;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Map;

/**
 * Круговой турнир тактик. Детерминирован: seed каждого матча фиксирован.
 */
public class Tournament {

    /** Порядок таблицы: очки ↓, победы ↓, имя ↑. */
    public static final Comparator<Standing> ORDER = Comparator
            .comparingInt(Standing::points).reversed()
            .thenComparing(Comparator.comparingInt(Standing::wins).reversed())
            .thenComparing(Standing::name);

    private final List<Participant> participants;
    private final long baseSeed;
    private final int maxTurns;

    public Tournament(List<Participant> participants, long baseSeed) {
        this(participants, baseSeed, BattleRunner.DEFAULT_MAX_TURNS);
    }

    public Tournament(List<Participant> participants, long baseSeed, int maxTurns) {
        if (participants.size() < 2) {
            throw new IllegalArgumentException("Нужно минимум 2 участника");
        }
        long unique = participants.stream().map(Participant::name).distinct().count();
        if (unique != participants.size()) {
            throw new IllegalArgumentException("Имена участников должны быть уникальны");
        }
        this.participants = List.copyOf(participants);
        this.baseSeed = baseSeed;
        this.maxTurns = maxTurns;
    }

    /**
     * Генерирует расписание: каждая пара играет дважды со сменой сторон.
     */
    public List<Match> fixtures() {
        List<Match> list = new ArrayList<>();
        long seed = baseSeed;
        for (int i = 0; i < participants.size(); i++) {
            for (int j = i + 1; j < participants.size(); j++) {
                list.add(new Match(participants.get(i), participants.get(j), seed++));
                list.add(new Match(participants.get(j), participants.get(i), seed++));
            }
        }
        return list;
    }

    /**
     * Прогоняет один матч.
     */
    public MatchResult play(Match m) {
        Game game = Battles.standard1v1(m.seed(), m.first().type(), m.second().type());
        Map<String, Bot> bots = Map.of(
                "T1", new Bot("T1", m.first().strategy()),
                "T2", new Bot("T2", m.second().strategy()));
        BattleResult r = new BattleRunner(maxTurns).run(game, bots);

        String winner = r.winnerId() == null ? null
                : r.winnerId().equals("T1") ? m.first().name() : m.second().name();
        return new MatchResult(m.first().name(), m.second().name(), m.seed(), winner);
    }

    /**
     * Прогоняет все матчи последовательно.
     */
    public List<MatchResult> playAll() {
        return fixtures().stream().map(this::play).toList();
    }

    /**
     * Считает таблицу по результатам матчей (Stream API).
     */
    public List<Standing> standings(List<MatchResult> matches) {
        return participants.stream()
                .map(p -> {
                    String name = p.name();
                    int wins = (int) matches.stream()
                            .filter(m -> involves(m, name) && name.equals(m.winner())).count();
                    int draws = (int) matches.stream()
                            .filter(m -> involves(m, name) && m.winner() == null).count();
                    int losses = (int) matches.stream()
                            .filter(m -> involves(m, name) && m.winner() != null
                                    && !m.winner().equals(name)).count();
                    return new Standing(name, wins, draws, losses, wins * 3 + draws);
                })
                .sorted(ORDER)
                .toList();
    }

    /**
     * Полный прогон турнира.
     */
    public TournamentReport run() {
        List<MatchResult> matches = playAll();
        return new TournamentReport(matches, standings(matches));
    }

    private boolean involves(MatchResult m, String name) {
        return m.first().equals(name) || m.second().equals(name);
    }
}