package cz.qplay.api.server;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface GameServerJpaRepository extends JpaRepository<GameServer, Long> {
    List<GameServer> findAllByOrderByNameAsc();
}
