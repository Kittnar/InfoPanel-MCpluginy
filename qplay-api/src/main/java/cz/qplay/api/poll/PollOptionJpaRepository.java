package cz.qplay.api.poll;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface PollOptionJpaRepository extends JpaRepository<PollOption, Long> {
    List<PollOption> findByPollIdOrderBySortOrderAsc(Long pollId);
}
