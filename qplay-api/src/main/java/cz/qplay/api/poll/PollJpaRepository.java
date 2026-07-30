package cz.qplay.api.poll;

import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.Instant;
import java.util.List;

public interface PollJpaRepository extends JpaRepository<Poll, Long> {

    @Query("select p from Poll p where p.active = true and (p.closesAt is null or p.closesAt > :now) order by p.createdAt desc")
    List<Poll> findActivePolls(@Param("now") Instant now, Pageable pageable);
}
