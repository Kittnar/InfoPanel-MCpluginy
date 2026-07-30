package cz.qplay.api.ticket;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.Instant;

/**
 * Mapování na tabulku {@code tickets} (viz db/schema.sql). Zprávy k ticketu
 * jsou v samostatné tabulce {@code ticket_messages}, viz {@link TicketMessage}.
 */
@Entity
@Table(name = "tickets")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Ticket {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "player_uuid", nullable = false, length = 36)
    private String playerUuid;

    @Column(name = "subject", nullable = false, length = 120)
    private String subject;

    @Column(name = "category", nullable = false, length = 32)
    private String category;

    @Column(name = "status", nullable = false, length = 16)
    private String status;

    @Column(name = "assigned_staff_uuid", length = 36)
    private String assignedStaffUuid;

    @Column(name = "rating")
    private Integer rating;

    @Column(name = "rating_comment")
    private String ratingComment;

    @Column(name = "created_at")
    private Instant createdAt;

    @Column(name = "updated_at")
    private Instant updatedAt;

    @Column(name = "closed_at")
    private Instant closedAt;
}
