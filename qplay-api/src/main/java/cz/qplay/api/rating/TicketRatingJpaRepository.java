package cz.qplay.api.rating;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.util.List;

public interface TicketRatingJpaRepository extends JpaRepository<TicketRatingView, Long> {

    @Query("select t.assignedStaffUuid as staffUuid, avg(t.rating) as avgRating, count(t.rating) as ratingCount "
            + "from TicketRatingView t "
            + "where t.rating is not null and t.assignedStaffUuid is not null "
            + "group by t.assignedStaffUuid "
            + "order by avg(t.rating) desc")
    List<StaffRatingAggregate> aggregateByStaff();
}
