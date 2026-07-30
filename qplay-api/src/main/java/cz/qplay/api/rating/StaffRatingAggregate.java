package cz.qplay.api.rating;

/** Projekce výsledku agregačního JPQL dotazu {@link TicketRatingJpaRepository#aggregateByStaff()}. */
public interface StaffRatingAggregate {
    String getStaffUuid();
    Double getAvgRating();
    Long getRatingCount();
}
