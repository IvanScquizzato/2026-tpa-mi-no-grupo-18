package ar.edu.utn.frba.dds.notificacion.main.config;

import ar.edu.utn.frba.dds.common.security.JwtUtil;
import ar.edu.utn.frba.dds.common.security.RabbitJwtSecurityInterceptor;
import org.springframework.amqp.core.Binding;
import org.springframework.amqp.core.BindingBuilder;
import org.springframework.amqp.core.DirectExchange;
import org.springframework.amqp.core.Queue;
import org.springframework.amqp.core.QueueBuilder;
import org.springframework.amqp.rabbit.config.SimpleRabbitListenerContainerFactory;
import org.springframework.amqp.rabbit.connection.ConnectionFactory;
import org.springframework.amqp.support.converter.MessageConverter;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration("notificacionRabbitMQConfig")
public class RabbitMQConfig {

  private static final String SUFIJO_RETRY = ".retry";
  private static final String SUFIJO_DLQ = ".dlq";

  @Bean
  public DirectExchange notificacionesRetryExchange(
      @Value("${donatrack.events.retry.exchange:notificaciones.retry.exchange}") String name) {
    return new DirectExchange(name, true, false);
  }

  @Bean
  public DirectExchange notificacionesDlqExchange(
      @Value("${donatrack.events.dlq.exchange:notificaciones.dlq.exchange}") String name) {
    return new DirectExchange(name, true, false);
  }

  // ---------- Colas principales: derivan a la retry queue ----------

  @Bean
  public Queue notificacionCriticaQueue(
      @Value("${donatrack.events.queues.notificacion.critica}") String name,
      DirectExchange notificacionesDlqExchange) {
    return colaPrincipal(name, notificacionesDlqExchange);
  }

  @Bean
  public Queue notificacionGeneralQueue(
      @Value("${donatrack.events.queues.notificacion.general}") String name,
      DirectExchange notificacionesDlqExchange) {
    return colaPrincipal(name, notificacionesDlqExchange);
  }

  @Bean
  public Queue notificacionBulkQueue(
      @Value("${donatrack.events.queues.notificacion.bulk}") String name,
      DirectExchange notificacionesDlqExchange) {
    return colaPrincipal(name, notificacionesDlqExchange);
  }

  // ---------- Retry queues: esperan el TTL y vuelven a la main queue ----------

  @Bean
  public Queue notificacionCriticaRetryQueue(
      @Value("${donatrack.events.queues.notificacion.critica}") String name,
      DirectExchange eventosExchange,
      @Value("${donatrack.events.retry.ttl-ms:30000}") int ttlMs) {
    return colaRetry(name, eventosExchange, ttlMs);
  }

  @Bean
  public Queue notificacionGeneralRetryQueue(
      @Value("${donatrack.events.queues.notificacion.general}") String name,
      DirectExchange eventosExchange,
      @Value("${donatrack.events.retry.ttl-ms:30000}") int ttlMs) {
    return colaRetry(name, eventosExchange, ttlMs);
  }

  @Bean
  public Queue notificacionBulkRetryQueue(
      @Value("${donatrack.events.queues.notificacion.bulk}") String name,
      DirectExchange eventosExchange,
      @Value("${donatrack.events.retry.ttl-ms:30000}") int ttlMs) {
    return colaRetry(name, eventosExchange, ttlMs);
  }

  // ---------- DLQ: parking para poison y máximo de intentos ----------

  @Bean
  public Queue notificacionCriticaDlq(
      @Value("${donatrack.events.queues.notificacion.critica}") String name) {
    return new Queue(name + SUFIJO_DLQ, true);
  }

  @Bean
  public Queue notificacionGeneralDlq(
      @Value("${donatrack.events.queues.notificacion.general}") String name) {
    return new Queue(name + SUFIJO_DLQ, true);
  }

  @Bean
  public Queue notificacionBulkDlq(
      @Value("${donatrack.events.queues.notificacion.bulk}") String name) {
    return new Queue(name + SUFIJO_DLQ, true);
  }

  // ---------- Bindings ----------

  @Bean
  public Binding notificacionCriticaBinding(
      Queue notificacionCriticaQueue,
      DirectExchange eventosExchange,
      @Value("${donatrack.events.routing-keys.notificacion.critica}") String routingKey) {
    return BindingBuilder.bind(notificacionCriticaQueue).to(eventosExchange).with(routingKey);
  }

  @Bean
  public Binding notificacionGeneralBinding(
      Queue notificacionGeneralQueue,
      DirectExchange eventosExchange,
      @Value("${donatrack.events.routing-keys.notificacion.general}") String routingKey) {
    return BindingBuilder.bind(notificacionGeneralQueue).to(eventosExchange).with(routingKey);
  }

  @Bean
  public Binding notificacionBulkBinding(
      Queue notificacionBulkQueue,
      DirectExchange eventosExchange,
      @Value("${donatrack.events.routing-keys.notificacion.bulk}") String routingKey) {
    return BindingBuilder.bind(notificacionBulkQueue).to(eventosExchange).with(routingKey);
  }

  @Bean
  public Binding notificacionCriticaRetryBinding(
      Queue notificacionCriticaRetryQueue,
      DirectExchange notificacionesRetryExchange,
      @Value("${donatrack.events.queues.notificacion.critica}") String name) {
    return BindingBuilder.bind(notificacionCriticaRetryQueue).to(notificacionesRetryExchange).with(name + SUFIJO_RETRY);
  }

  @Bean
  public Binding notificacionGeneralRetryBinding(
      Queue notificacionGeneralRetryQueue,
      DirectExchange notificacionesRetryExchange,
      @Value("${donatrack.events.queues.notificacion.general}") String name) {
    return BindingBuilder.bind(notificacionGeneralRetryQueue).to(notificacionesRetryExchange).with(name + SUFIJO_RETRY);
  }

  @Bean
  public Binding notificacionBulkRetryBinding(
      Queue notificacionBulkRetryQueue,
      DirectExchange notificacionesRetryExchange,
      @Value("${donatrack.events.queues.notificacion.bulk}") String name) {
    return BindingBuilder.bind(notificacionBulkRetryQueue).to(notificacionesRetryExchange).with(name + SUFIJO_RETRY);
  }

  @Bean
  public Binding notificacionCriticaDlqBinding(
      Queue notificacionCriticaDlq,
      DirectExchange notificacionesDlqExchange,
      @Value("${donatrack.events.queues.notificacion.critica}") String name) {
    return BindingBuilder.bind(notificacionCriticaDlq).to(notificacionesDlqExchange).with(name + SUFIJO_DLQ);
  }

  @Bean
  public Binding notificacionGeneralDlqBinding(
      Queue notificacionGeneralDlq,
      DirectExchange notificacionesDlqExchange,
      @Value("${donatrack.events.queues.notificacion.general}") String name) {
    return BindingBuilder.bind(notificacionGeneralDlq).to(notificacionesDlqExchange).with(name + SUFIJO_DLQ);
  }

  @Bean
  public Binding notificacionBulkDlqBinding(
      Queue notificacionBulkDlq,
      DirectExchange notificacionesDlqExchange,
      @Value("${donatrack.events.queues.notificacion.bulk}") String name) {
    return BindingBuilder.bind(notificacionBulkDlq).to(notificacionesDlqExchange).with(name + SUFIJO_DLQ);
  }

  // ---------- Listener con error handler para poison messages ----------

  @Bean
  public SimpleRabbitListenerContainerFactory notificacionRabbitListenerContainerFactory(
      ConnectionFactory connectionFactory,
      JwtUtil jwtUtil,
      MessageConverter messageConverter) {
    SimpleRabbitListenerContainerFactory factory = new SimpleRabbitListenerContainerFactory();
    factory.setConnectionFactory(connectionFactory);
    factory.setMessageConverter(messageConverter);
    factory.setAdviceChain(new RabbitJwtSecurityInterceptor(jwtUtil));
    factory.setDefaultRequeueRejected(false);
    return factory;
  }

  private Queue colaPrincipal(String name, DirectExchange dlqExchange) {
    return QueueBuilder.durable(name)
        .deadLetterExchange(dlqExchange.getName())
        .deadLetterRoutingKey(name + SUFIJO_DLQ)
        .build();
  }

  private Queue colaRetry(String name, DirectExchange eventosExchange, int ttlMs) {
    return QueueBuilder.durable(name + SUFIJO_RETRY)
        .ttl(ttlMs)
        .deadLetterExchange(eventosExchange.getName())
        .deadLetterRoutingKey(name)
        .build();
  }
}
