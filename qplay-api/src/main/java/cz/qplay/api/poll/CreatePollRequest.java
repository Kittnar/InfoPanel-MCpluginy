package cz.qplay.api.poll;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

import java.time.Instant;
import java.util.List;

public record CreatePollRequest(
        @NotBlank String question,
        @Size(min = 2, message = "Anketa musí mít alespoň 2 možnosti.")
        List<@NotBlank String> options,
        Instant closesAt
) {
}
