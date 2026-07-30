package cz.qplay.api.ban;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.Instant;
import java.util.List;

public interface BanJpaRepository extends JpaRepository<Ban, Long> {

    List<Ban> findByPlayerUuidOrderByCreatedAtDesc(String playerUuid);

    List<Ban> findAllByOrderByCreatedAtDesc();

    /** Aktivní = nezrušený a (bez expirace, nebo expirace v budoucnu); volitelně filtrováno typem. */
    @Query("""
            SELECT b FROM Ban b
            WHERE b.revoked = false
              AND (b.expiresAt IS NULL OR b.expiresAt > :now)
              AND (:type IS NULL OR b.type = :type)
            ORDER BY b.createdAt DESC
            """)
    List<Ban> findActive(@Param("type") String type, @Param("now") Instant now);
}
