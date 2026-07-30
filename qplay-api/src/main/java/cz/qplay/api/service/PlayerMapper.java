package cz.qplay.api.service;

import cz.qplay.api.domain.Player;
import cz.qplay.api.dto.PlayerProfileResponse;

final class PlayerMapper {

    private PlayerMapper() {
    }

    static PlayerProfileResponse toProfile(Player p) {
        return PlayerProfileResponse.builder()
                .uuid(p.getUuid())
                .nick(p.getNick())
                .email(p.getEmail())
                .groupName(p.getGroupName())
                .vipActive(p.hasActiveVip())
                .vipExpiresAt(p.getVipExpiresAt())
                .coins(p.getCoins())
                .crates(p.getCrates())
                .lastIp(p.getLastIp())
                .firstLogin(p.getFirstLogin())
                .lastLogin(p.getLastLogin())
                .playtimeSeconds(p.getPlaytimeSeconds())
                .allowPasswordlessLogin(p.isAllowPasswordlessLogin())
                .allowForeignCountry(p.isAllowForeignCountry())
                .allowEmailNotifications(p.isAllowEmailNotifications())
                .build();
    }
}
