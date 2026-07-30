package cz.qplay.api.excuse;

import cz.qplay.api.domain.Player;
import cz.qplay.api.exception.ApiException;
import cz.qplay.api.repository.PlayerJpaRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.time.LocalDate;
import java.util.List;

/** Omluvenky staffu - nahlášení plánované nepřítomnosti a jejich schvalování adminem. */
@Service
public class ExcuseService {

    private final StaffExcuseJpaRepository excuses;
    private final PlayerJpaRepository players;

    public ExcuseService(StaffExcuseJpaRepository excuses, PlayerJpaRepository players) {
        this.excuses = excuses;
        this.players = players;
    }

    @Transactional
    public StaffExcuseResponse create(String staffUuid, LocalDate dateFrom, LocalDate dateTo, String reason) {
        if (dateTo.isBefore(dateFrom)) {
            throw ApiException.badRequest("Datum 'do' nemůže být dřív než datum 'od'.");
        }

        StaffExcuse excuse = excuses.save(StaffExcuse.builder()
                .staffUuid(staffUuid)
                .dateFrom(dateFrom)
                .dateTo(dateTo)
                .reason(reason.trim())
                .createdAt(Instant.now())
                .acknowledged(false)
                .build());

        return toResponse(excuse);
    }

    @Transactional(readOnly = true)
    public List<StaffExcuseResponse> mine(String staffUuid) {
        return excuses.findByStaffUuidOrderByDateFromDesc(staffUuid).stream()
                .map(this::toResponse)
                .toList();
    }

    @Transactional(readOnly = true)
    public List<StaffExcuseResponse> listAll() {
        return excuses.findAllByOrderByCreatedAtDesc().stream()
                .map(this::toResponse)
                .toList();
    }

    @Transactional
    public StaffExcuseResponse acknowledge(Long id, String adminUuid) {
        StaffExcuse excuse = excuses.findById(id)
                .orElseThrow(() -> ApiException.notFound("Omluvenka nenalezena."));
        excuse.setAcknowledged(true);
        excuse.setAcknowledgedBy(adminUuid);
        excuses.save(excuse);
        return toResponse(excuse);
    }

    private StaffExcuseResponse toResponse(StaffExcuse e) {
        String staffNick = players.findById(e.getStaffUuid()).map(Player::getNick).orElse("Neznámý");
        String ackNick = e.getAcknowledgedBy() == null
                ? null
                : players.findById(e.getAcknowledgedBy()).map(Player::getNick).orElse("Neznámý");

        return StaffExcuseResponse.builder()
                .id(e.getId())
                .staffUuid(e.getStaffUuid())
                .staffNick(staffNick)
                .dateFrom(e.getDateFrom())
                .dateTo(e.getDateTo())
                .reason(e.getReason())
                .createdAt(e.getCreatedAt())
                .acknowledged(e.isAcknowledged())
                .acknowledgedByNick(ackNick)
                .build();
    }
}
