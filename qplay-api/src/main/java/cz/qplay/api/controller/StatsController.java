package cz.qplay.api.controller;

import cz.qplay.api.dto.StaffStatsResponse;
import cz.qplay.api.dto.StatsLeaderboardResponse;
import cz.qplay.api.service.StatsService;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.time.LocalDate;
import java.time.YearMonth;
import java.time.format.DateTimeFormatter;

@RestController
@RequestMapping("/api/stats")
public class StatsController {

    private final StatsService statsService;

    public StatsController(StatsService statsService) {
        this.statsService = statsService;
    }

    @GetMapping("/daily")
    public StaffStatsResponse daily(@AuthenticationPrincipal String uuid,
                                     @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate date) {
        return statsService.daily(uuid, date);
    }

    @GetMapping("/monthly")
    public StaffStatsResponse monthly(@AuthenticationPrincipal String uuid,
                                       @RequestParam String month) {
        return statsService.monthly(uuid, YearMonth.parse(month, DateTimeFormatter.ofPattern("yyyy-MM")));
    }

    @GetMapping("/leaderboard")
    public StatsLeaderboardResponse leaderboard(@AuthenticationPrincipal String uuid) {
        return statsService.leaderboard(uuid);
    }
}
