package cz.qplay.api.dto;

/** Jednotlivá pole jsou nullable - mění se jen ty, které klient pošle. */
public record UpdateTogglesRequest(
        Boolean allowPasswordlessLogin,
        Boolean allowForeignCountry,
        Boolean allowEmailNotifications
) {
}
