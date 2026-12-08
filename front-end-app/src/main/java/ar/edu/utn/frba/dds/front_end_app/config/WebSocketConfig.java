package ar.edu.utn.frba.dds.front_end_app.config;

import org.springframework.context.annotation.Configuration;
import org.springframework.messaging.simp.config.MessageBrokerRegistry;
import org.springframework.web.socket.config.annotation.EnableWebSocketMessageBroker;
import org.springframework.web.socket.config.annotation.StompEndpointRegistry;
import org.springframework.web.socket.config.annotation.WebSocketMessageBrokerConfigurer;

@Configuration
@EnableWebSocketMessageBroker
public class WebSocketConfig implements WebSocketMessageBrokerConfigurer {

    @Override
    public void configureMessageBroker(MessageBrokerRegistry config) {
        config.enableSimpleBroker("/topic", "/queue");
        config.setApplicationDestinationPrefixes("/app");
        config.setUserDestinationPrefix("/user");
    }

    @Override
    public void registerStompEndpoints(StompEndpointRegistry registry) {
        registry.addEndpoint("/ws-rutas")
                .setAllowedOriginPatterns("*")
                .withSockJS();

        registry.addEndpoint("/ws-rutas")
                .setAllowedOriginPatterns("*");

        // Actualización en vivo de Incentivos: solo entrega a la sesión del donante.
        registry.addEndpoint("/ws-incentivos")
                .setAllowedOriginPatterns("*")
                .addInterceptors(new IdUsuarioAuthHandshakeInterceptor())
                .setHandshakeHandler(new IdUsuarioAuthHandshakeHandler())
                .withSockJS();
    }
}
