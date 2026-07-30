package cz.qplay.api.server.dto;

import lombok.Builder;

import java.util.List;

@Builder
public record ServerConsoleResponse(List<String> lines) {
}
