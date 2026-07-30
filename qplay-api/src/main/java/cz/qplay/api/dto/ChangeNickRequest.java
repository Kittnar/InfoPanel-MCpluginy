package cz.qplay.api.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;

public record ChangeNickRequest(
        @NotBlank @Pattern(regexp = "^[a-zA-Z0-9_]{3,16}$", message = "Nick smí obsahovat pouze písmena, čísla a podtržítka (3-16 znaků)")
        String newNick
) {
}
