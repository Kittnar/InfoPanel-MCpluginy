package cz.qplay.api.rating;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/**
 * Zjednodušené - jen ke čtení - mapování na tabulku {@code tickets}, omezené
 * na sloupce potřebné pro žebříček hodnocení staffu (sekce "Hodnocení").
 * Plnohodnotná entita ticketu žije v modulu Podpory, tahle se s ní nekříží,
 * protože se přes ni nikdy nezapisuje.
 */
@Entity
@Table(name = "tickets")
@Getter
@Setter
@NoArgsConstructor
public class TicketRatingView {

    @Id
    @Column(name = "id")
    private Long id;

    @Column(name = "assigned_staff_uuid", length = 36)
    private String assignedStaffUuid;

    @Column(name = "rating")
    private Integer rating;
}
