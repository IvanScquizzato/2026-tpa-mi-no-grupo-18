package ar.edu.utn.frba.dds.notificacionService.main.config;

import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.PropertySource;

@Configuration
@PropertySource(value = "file:.env.twilio.local", ignoreResourceNotFound = true)
public class DotenvConfig {
}
