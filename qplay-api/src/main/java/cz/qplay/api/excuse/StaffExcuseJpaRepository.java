package cz.qplay.api.excuse;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface StaffExcuseJpaRepository extends JpaRepository<StaffExcuse, Long> {
    List<StaffExcuse> findByStaffUuidOrderByDateFromDesc(String staffUuid);

    List<StaffExcuse> findAllByOrderByCreatedAtDesc();
}
