package cz.qplay.api.rating;

import cz.qplay.api.domain.Player;
import cz.qplay.api.repository.PlayerJpaRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;

/** Žebříček hodnocení staffu (sekce "Hodnocení") - agregace z ticketů. */
@Service
public class RatingService {

    private final TicketRatingJpaRepository tickets;
    private final PlayerJpaRepository players;

    public RatingService(TicketRatingJpaRepository tickets, PlayerJpaRepository players) {
        this.tickets = tickets;
        this.players = players;
    }

    @Transactional(readOnly = true)
    public List<StaffRatingEntry> leaderboard() {
        List<StaffRatingAggregate> aggregates = tickets.aggregateByStaff();
        List<StaffRatingEntry> result = new ArrayList<>();

        int rank = 1;
        for (StaffRatingAggregate agg : aggregates) {
            String nick = players.findById(agg.getStaffUuid())
                    .map(Player::getNick)
                    .orElse("Neznámý hráč");
            result.add(StaffRatingEntry.builder()
                    .rank(rank++)
                    .staffUuid(agg.getStaffUuid())
                    .staffNick(nick)
                    .avgRating(agg.getAvgRating() == null ? 0.0 : agg.getAvgRating())
                    .ratingCount(agg.getRatingCount() == null ? 0 : agg.getRatingCount())
                    .build());
        }
        return result;
    }
}
