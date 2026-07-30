package cz.qplay.api.dto;

import jakarta.validation.constraints.NotBlank;

public record ActivateVipCodeRequest(@NotBlank String code) {
}
