package cz.qplay.api.poll;

import cz.qplay.api.exception.ApiException;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * Logika sekce "Anketa" - hlasování hráčů + správa anket pro staff
 * (vytvoření nové ankety, uzavření aktuální).
 */
@Service
public class PollService {

    private final PollJpaRepository polls;
    private final PollOptionJpaRepository pollOptions;
    private final PollVoteJpaRepository pollVotes;

    public PollService(PollJpaRepository polls, PollOptionJpaRepository pollOptions, PollVoteJpaRepository pollVotes) {
        this.polls = polls;
        this.pollOptions = pollOptions;
        this.pollVotes = pollVotes;
    }

    @Transactional(readOnly = true)
    public PollResponse activePoll(String callerUuid) {
        Poll poll = polls.findActivePolls(Instant.now(), PageRequest.of(0, 1)).stream()
                .findFirst()
                .orElseThrow(() -> ApiException.notFound("Aktuálně neběží žádná anketa."));
        return toResponse(poll, callerUuid);
    }

    @Transactional
    public void vote(Long pollId, String playerUuid, Long optionId) {
        Poll poll = polls.findById(pollId)
                .orElseThrow(() -> ApiException.notFound("Anketa nenalezena."));

        if (!isOpen(poll)) {
            throw ApiException.badRequest("Tato anketa je již uzavřená.");
        }

        PollOption option = pollOptions.findById(optionId)
                .filter(o -> o.getPollId().equals(pollId))
                .orElseThrow(() -> ApiException.badRequest("Zvolená možnost k této anketě nepatří."));

        if (pollVotes.findByPollIdAndPlayerUuid(pollId, playerUuid).isPresent()) {
            throw ApiException.conflict("V této anketě jsi už hlasoval.");
        }

        pollVotes.save(PollVote.builder()
                .pollId(pollId)
                .optionId(option.getId())
                .playerUuid(playerUuid)
                .createdAt(Instant.now())
                .build());
    }

    @Transactional
    public PollResponse create(String creatorUuid, CreatePollRequest request) {
        Poll poll = Poll.builder()
                .question(request.question().trim())
                .createdBy(creatorUuid)
                .createdAt(Instant.now())
                .closesAt(request.closesAt())
                .active(true)
                .build();
        poll = polls.save(poll);

        int sortOrder = 0;
        for (String label : request.options()) {
            pollOptions.save(PollOption.builder()
                    .pollId(poll.getId())
                    .label(label.trim())
                    .sortOrder(sortOrder++)
                    .build());
        }

        return toResponse(poll, creatorUuid);
    }

    @Transactional
    public void close(Long pollId) {
        Poll poll = polls.findById(pollId)
                .orElseThrow(() -> ApiException.notFound("Anketa nenalezena."));
        poll.setActive(false);
        polls.save(poll);
    }

    private boolean isOpen(Poll poll) {
        return poll.isActive() && (poll.getClosesAt() == null || poll.getClosesAt().isAfter(Instant.now()));
    }

    private PollResponse toResponse(Poll poll, String callerUuid) {
        List<PollOption> options = pollOptions.findByPollIdOrderBySortOrderAsc(poll.getId());
        List<PollVote> votes = pollVotes.findByPollId(poll.getId());

        Map<Long, Long> countByOption = votes.stream()
                .collect(Collectors.groupingBy(PollVote::getOptionId, Collectors.counting()));
        long total = votes.size();

        Long votedOptionId = votes.stream()
                .filter(v -> v.getPlayerUuid().equals(callerUuid))
                .map(PollVote::getOptionId)
                .findFirst()
                .orElse(null);

        List<PollOptionResult> results = options.stream()
                .map(o -> {
                    long optionVotes = countByOption.getOrDefault(o.getId(), 0L);
                    double percentage = total == 0 ? 0.0 : (optionVotes * 100.0) / total;
                    return PollOptionResult.builder()
                            .id(o.getId())
                            .label(o.getLabel())
                            .votes(optionVotes)
                            .percentage(percentage)
                            .build();
                })
                .toList();

        return PollResponse.builder()
                .id(poll.getId())
                .question(poll.getQuestion())
                .createdAt(poll.getCreatedAt())
                .closesAt(poll.getClosesAt())
                .active(poll.isActive())
                .votingOpen(isOpen(poll))
                .options(results)
                .totalVotes(total)
                .voted(votedOptionId != null)
                .votedOptionId(votedOptionId)
                .build();
    }
}
