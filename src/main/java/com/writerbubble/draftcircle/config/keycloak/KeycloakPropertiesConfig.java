package com.writerbubble.draftcircle.config.keycloak;

import lombok.Data;
import lombok.Getter;
import lombok.Setter;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

@Data
@Component
@ConfigurationProperties(prefix = "keycloak", ignoreUnknownFields = false)
public class KeycloakPropertiesConfig {

    /**
     * keycloak realm name
     */
    private String realm;

    /**
     * server endpoint
     */
    private String authServerUrl;


    /**
     * Keycloak client properties
     */
    private final Application application = new Application();


    @Getter
    @Setter
    public static class Application {
        private String clientId;


        private String clientSecret;
    }
}
