package ar.edu.utn.frba.dds.notificacion.main.config;

import org.springframework.amqp.core.Binding;
import org.springframework.amqp.core.BindingBuilder;
import org.springframework.amqp.core.DirectExchange;
import org.springframework.amqp.core.Queue;
import org.springframework.amqp.rabbit.connection.ConnectionFactory;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.amqp.support.converter.JacksonJsonMessageConverter;
import org.springframework.amqp.support.converter.MessageConverter;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class RabbitMQConfig {

    @Bean
    public DirectExchange eventosExchange(@Value("${donatrack.events.exchange}") String name) {
        return new DirectExchange(name, true, false);
    }

    @Bean
    public Queue notificacionesQueue(@Value("${donatrack.events.queues.notificaciones}") String name) {
        return new Queue(name, true);
    }

    @Bean
    public Queue notificacionQueue(@Value("${donatrack.events.queues.notificacion}") String name) {
        return new Queue(name, true);
    }

    @Bean
    public Binding notificacionesBinding(Queue notificacionesQueue, DirectExchange eventosExchange,
            @Value("${donatrack.events.routing-keys.notificaciones}") String routingKey) {
        return BindingBuilder.bind(notificacionesQueue).to(eventosExchange).with(routingKey);
    }

    @Bean
    public Binding notificacionBinding(Queue notificacionQueue, DirectExchange eventosExchange,
            @Value("${donatrack.events.routing-keys.notificaciones}") String routingKey) {
        return BindingBuilder.bind(notificacionQueue).to(eventosExchange).with(routingKey);
    }

    @Bean
    public MessageConverter jsonMessageConverter() {
        return new JacksonJsonMessageConverter();
    }

    @Bean
    public RabbitTemplate rabbitTemplate(ConnectionFactory connectionFactory, MessageConverter messageConverter) {
        RabbitTemplate template = new RabbitTemplate(connectionFactory);
        template.setMessageConverter(messageConverter);
        return template;
    }
}
