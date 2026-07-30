package cz.qplay.api.domain;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.math.BigDecimal;
import java.time.LocalDate;

@Entity
@Table(name = "staff_daily_stats")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class StaffDailyStat {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "staff_uuid", nullable = false, length = 36)
    private String staffUuid;

    @Column(name = "stat_date", nullable = false)
    private LocalDate statDate;

    @Column(name = "tickets_count", nullable = false)
    private int ticketsCount;

    @Column(name = "avg_message_length", nullable = false)
    private int avgMessageLength;

    @Column(name = "avg_rating", nullable = false)
    private BigDecimal avgRating;

    @Column(name = "rating_count", nullable = false)
    private int ratingCount;

    @Column(name = "screenshares", nullable = false)
    private int screenshares;

    @Column(name = "permabans", nullable = false)
    private int permabans;

    @Column(name = "permaunbans", nullable = false)
    private int permaunbans;

    @Column(name = "tempbans", nullable = false)
    private int tempbans;

    @Column(name = "tempunbans", nullable = false)
    private int tempunbans;

    @Column(name = "mutes", nullable = false)
    private int mutes;

    @Column(name = "unmutes", nullable = false)
    private int unmutes;

    @Column(name = "coins_earned", nullable = false)
    private long coinsEarned;
}
