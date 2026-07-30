package cz.qplay.api.domain;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.Instant;

@Entity
@Table(name = "vip_codes")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class VipCode {

    @Id
    @Column(name = "code", length = 32, nullable = false)
    private String code;

    @Column(name = "duration_days")
    private Integer durationDays;

    @Column(name = "coins_bonus", nullable = false)
    private long coinsBonus;

    @Column(name = "crates_bonus", nullable = false)
    private int cratesBonus;

    @Column(name = "created_by")
    private String createdBy;

    @Column(name = "created_at")
    private Instant createdAt;

    @Column(name = "used_by")
    private String usedBy;

    @Column(name = "used_at")
    private Instant usedAt;

    public boolean isUsed() {
        return usedBy != null;
    }
}
