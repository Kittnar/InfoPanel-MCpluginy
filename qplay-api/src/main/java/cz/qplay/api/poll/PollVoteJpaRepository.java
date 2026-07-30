package cz.qplay.api.poll;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface PollVoteJpaRepository extends JpaRepository<PollVote, Long> {
    List<PollVote> findByPollId(Long pollId);

    Optional<PollVote> findByPollIdAndPlayerUuid(Long pollId, String playerUuid);
}
