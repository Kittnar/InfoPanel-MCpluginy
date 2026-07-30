package cz.qplay.api.service;

import cz.qplay.api.domain.Player;
import cz.qplay.api.domain.StaffDailyStat;
import cz.qplay.api.dto.LeaderboardEntryResponse;
import cz.qplay.api.dto.StaffStatsResponse;
import cz.qplay.api.dto.StatsLeaderboardResponse;
import cz.qplay.api.exception.ApiException;
import cz.qplay.api.repository.PlayerJpaRepository;
import cz.qplay.api.repository.StaffDailyStatJpaRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.YearMonth;
import java.util.ArrayList;
import java.util.List;
import java.util.function.ToLongFunction;

/**
 * Zdrojová data pro sekce "Odměny - den / měsíc" na obrazovce Domů a pro
 * žebříčky v sekci "Statistiky".
 *
 * <p>Tabulka {@code staff_daily_stats} je zatím plněna jen ručně / budoucím
 * modulem pro tickety a admin nástroje (mimo rozsah aktuálního jádra) - proto
 * bez záznamů vrací nulové hodnoty, přesně jako v referenčním screenshotu.
 */
@Service
public class StatsService {

    private static final int LEADERBOARD_SIZE = 10;

    private final StaffDailyStatJpaRepository repository;
    private final PlayerJpaRepository players;

    public StatsService(StaffDailyStatJpaRepository repository, PlayerJpaRepository players) {
        this.repository = repository;
        this.players = players;
    }

    @Transactional(readOnly = true)
    public StaffStatsResponse daily(String staffUuid, LocalDate date) {
        return repository.findByStaffUuidAndStatDate(staffUuid, date)
                .map(this::toResponse)
                .orElseGet(StaffStatsResponse::empty);
    }

    @Transactional(readOnly = true)
    public StaffStatsResponse monthly(String staffUuid, YearMonth month) {
        List<StaffDailyStat> rows = repository.findByStaffUuidAndStatDateBetween(
                staffUuid, month.atDay(1), month.atEndOfMonth());

        if (rows.isEmpty()) {
            return StaffStatsResponse.empty();
        }

        int tickets = rows.stream().mapToInt(StaffDailyStat::getTicketsCount).sum();
        int ratingCount = rows.stream().mapToInt(StaffDailyStat::getRatingCount).sum();
        double avgRating = rows.stream()
                .mapToDouble(r -> r.getAvgRating().doubleValue() * r.getRatingCount())
                .sum();
        int avgMessageLength = (int) Math.round(rows.stream().mapToInt(StaffDailyStat::getAvgMessageLength).average().orElse(0));

        return StaffStatsResponse.builder()
                .ticketsCount(tickets)
                .avgMessageLength(avgMessageLength)
                .avgRating(ratingCount == 0 ? 0 : avgRating / ratingCount)
                .ratingCount(ratingCount)
                .screenshares(rows.stream().mapToInt(StaffDailyStat::getScreenshares).sum())
                .permabans(rows.stream().mapToInt(StaffDailyStat::getPermabans).sum())
                .permaunbans(rows.stream().mapToInt(StaffDailyStat::getPermaunbans).sum())
                .tempbans(rows.stream().mapToInt(StaffDailyStat::getTempbans).sum())
                .tempunbans(rows.stream().mapToInt(StaffDailyStat::getTempunbans).sum())
                .mutes(rows.stream().mapToInt(StaffDailyStat::getMutes).sum())
                .unmutes(rows.stream().mapToInt(StaffDailyStat::getUnmutes).sum())
                .coinsEarned(rows.stream().mapToLong(StaffDailyStat::getCoinsEarned).sum())
                .build();
    }

    private StaffStatsResponse toResponse(StaffDailyStat r) {
        return StaffStatsResponse.builder()
                .ticketsCount(r.getTicketsCount())
                .avgMessageLength(r.getAvgMessageLength())
                .avgRating(r.getAvgRating().doubleValue())
                .ratingCount(r.getRatingCount())
                .screenshares(r.getScreenshares())
                .permabans(r.getPermabans())
                .permaunbans(r.getPermaunbans())
                .tempbans(r.getTempbans())
                .tempunbans(r.getTempunbans())
                .mutes(r.getMutes())
                .unmutes(r.getUnmutes())
                .coinsEarned(r.getCoinsEarned())
                .build();
    }

    @Transactional(readOnly = true)
    public StatsLeaderboardResponse leaderboard(String callerUuid) {
        List<Player> byCoins = players.findAllByOrderByCoinsDesc();
        List<Player> byPlaytime = players.findAllByOrderByPlaytimeSecondsDesc();

        Player caller = players.findById(callerUuid)
                .orElseThrow(() -> ApiException.notFound("Hráč nenalezen."));

        return StatsLeaderboardResponse.builder()
                .topCoins(toEntries(byCoins, Player::getCoins))
                .topPlaytime(toEntries(byPlaytime, Player::getPlaytimeSeconds))
                .myCoinsRank(rankOf(byCoins, callerUuid))
                .myCoins(caller.getCoins())
                .myPlaytimeRank(rankOf(byPlaytime, callerUuid))
                .myPlaytime(caller.getPlaytimeSeconds())
                .build();
    }

    private List<LeaderboardEntryResponse> toEntries(List<Player> ordered, ToLongFunction<Player> valueOf) {
        List<LeaderboardEntryResponse> result = new ArrayList<>();
        for (int i = 0; i < ordered.size() && i < LEADERBOARD_SIZE; i++) {
            Player p = ordered.get(i);
            result.add(LeaderboardEntryResponse.builder()
                    .rank(i + 1)
                    .nick(p.getNick())
                    .value(valueOf.applyAsLong(p))
                    .build());
        }
        return result;
    }

    private int rankOf(List<Player> ordered, String uuid) {
        for (int i = 0; i < ordered.size(); i++) {
            if (ordered.get(i).getUuid().equals(uuid)) {
                return i + 1;
            }
        }
        return -1;
    }
}
