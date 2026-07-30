package cz.qplay.api.excuse;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

import java.time.LocalDate;

public record CreateExcuseRequest(
        @NotNull LocalDate dateFrom,
        @NotNull LocalDate dateTo,
        @NotBlank String reason
) {
}
