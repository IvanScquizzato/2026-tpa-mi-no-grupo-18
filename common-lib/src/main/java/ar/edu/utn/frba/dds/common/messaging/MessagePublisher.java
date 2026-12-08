package ar.edu.utn.frba.dds.common.messaging;

public interface MessagePublisher {
    void notifyUser(String severity, NotificationDto notificationDto);
    void publish(String routingKey, Object dto);

    /**
     * Publica en el momento, sin diferir al commit. Se usa desde un outbox o desde un
     * publicador que ya resolvió su propio afterCommit.
     */
    void publishNow(String routingKey, Object dto);
}
