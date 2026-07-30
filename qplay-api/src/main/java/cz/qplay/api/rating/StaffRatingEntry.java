package cz.qplay.api.rating;

import lombok.Builder;

@Builder
public record StaffRatingEntry(
        int rank,
        String staffUuid,
        String staffNick,
        double avgRating,
        long ratingCount
) {
}
