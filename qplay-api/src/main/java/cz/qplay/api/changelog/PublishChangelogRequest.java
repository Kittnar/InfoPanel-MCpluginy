package cz.qplay.api.changelog;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record PublishChangelogRequest(
        @NotBlank @Size(max = 120) String title,
        @NotBlank String body,
        String tag
) {
}
