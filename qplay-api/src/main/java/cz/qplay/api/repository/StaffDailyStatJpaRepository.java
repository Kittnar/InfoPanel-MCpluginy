package cz.qplay.api.repository;

import cz.qplay.api.domain.StaffDailyStat;
import org.springframework.data.jpa.repository.JpaRepository;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

public interface StaffDailyStatJpaRepository extends JpaRepository<StaffDailyStat, Long> {
    Optional<StaffDailyStat> findByStaffUuidAndStatDate(String staffUuid, LocalDate statDate);

    List<StaffDailyStat> findByStaffUuidAndStatDateBetween(String staffUuid, LocalDate from, LocalDate to);
}
