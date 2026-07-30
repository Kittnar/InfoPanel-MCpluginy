package cz.qplay.api.repository;

import cz.qplay.api.domain.Player;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface PlayerJpaRepository extends JpaRepository<Player, String> {
    Optional<Player> findByEmailIgnoreCase(String email);
    Optional<Player> findByNickIgnoreCase(String nick);
    boolean existsByNickIgnoreCase(String nick);

    // Pro žebříčky v sekci "Statistiky" - pořadí i vlastní pozice hráče se
    // dopočítávají v Javě nad celým seřazeným seznamem, viz StatsService.
    List<Player> findAllByOrderByCoinsDesc();
    List<Player> findAllByOrderByPlaytimeSecondsDesc();
}
