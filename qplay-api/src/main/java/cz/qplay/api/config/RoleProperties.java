package cz.qplay.api.config;

import org.springframework.boot.context.properties.ConfigurationProperties;

import java.util.List;
import java.util.Map;

/**
 * Mapování herní skupiny ({@code players.group_name}) na množinu oprávnění,
 * viz {@code application.yml: qplay.roles}. Skupina, která tu není uvedená,
 * dostane automaticky jen PLAYER.
 */
@ConfigurationProperties(prefix = "qplay")
public record RoleProperties(Map<String, List<String>> roles) {

    public List<String> authoritiesFor(String groupName) {
        if (groupName == null) {
            return List.of("PLAYER");
        }
        return roles.entrySet().stream()
                .filter(entry -> entry.getKey().equalsIgnoreCase(groupName))
                .map(Map.Entry::getValue)
                .findFirst()
                .orElse(List.of("PLAYER"));
    }
}
