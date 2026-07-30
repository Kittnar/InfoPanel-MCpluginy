package cz.qplay.api.repository;

import cz.qplay.api.domain.AuditLog;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface AuditLogJpaRepository extends JpaRepository<AuditLog, Long> {

    /** Posledních 25 záznamů hráče, používá obrazovka "Lookup". */
    List<AuditLog> findTop25ByPlayerUuidOrderByCreatedAtDesc(String playerUuid);
}
