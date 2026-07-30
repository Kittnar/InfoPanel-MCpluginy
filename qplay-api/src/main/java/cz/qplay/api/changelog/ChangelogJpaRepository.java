package cz.qplay.api.changelog;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface ChangelogJpaRepository extends JpaRepository<ChangelogEntry, Long> {

    List<ChangelogEntry> findAllByOrderByPublishedAtDesc();
}
