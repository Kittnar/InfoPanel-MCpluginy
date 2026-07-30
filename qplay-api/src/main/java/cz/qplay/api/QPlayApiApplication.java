package cz.qplay.api;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.context.properties.ConfigurationPropertiesScan;

/**
 * QPlay API - REST backend obsluhující webový panel (qplay-web).
 *
 * <p>Čte/píše do stejné MySQL databáze jako herní plugin (qplay-plugin) -
 * viz {@code db/schema.sql} v kořeni monorepa. Plugin je "zdroj pravdy" pro
 * živá herní data (playtime, poslední IP...), API je "zdroj pravdy" pro
 * panelové operace (autentizace, změna hesla/nicku, aktivace VIP kódů,
 * přepínače soukromí).
 */
@SpringBootApplication
@ConfigurationPropertiesScan
public class QPlayApiApplication {
    public static void main(String[] args) {
        SpringApplication.run(QPlayApiApplication.class, args);
    }
}
