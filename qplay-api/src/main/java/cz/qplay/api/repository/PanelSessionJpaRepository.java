package cz.qplay.api.repository;

import cz.qplay.api.domain.PanelSession;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface PanelSessionJpaRepository extends JpaRepository<PanelSession, Long> {
    Optional<PanelSession> findBySessionId(String sessionId);
    List<PanelSession> findByPlayerUuidOrderByCreatedAtDesc(String playerUuid);
    List<PanelSession> findAllByOrderByCreatedAtDesc();
}
