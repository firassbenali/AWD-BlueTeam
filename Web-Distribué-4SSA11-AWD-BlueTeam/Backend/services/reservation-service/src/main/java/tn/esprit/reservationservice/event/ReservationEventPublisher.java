package tn.esprit.reservationservice.event;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.amqp.AmqpException;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Component;
import tn.esprit.reservationservice.entity.Reservation;

import java.util.Map;

/**
 * Publie les événements métier de réservation vers RabbitMQ (Notification, Payment).
 * Actif uniquement lorsque app.rabbitmq.enabled=true.
 */
@Component
public class ReservationEventPublisher {

    private static final Logger log = LoggerFactory.getLogger(ReservationEventPublisher.class);

    private final RabbitTemplate rabbitTemplate;
    private final boolean enabled;
    private final String exchange;
    private final String createdKey;
    private final String confirmedKey;
    private final String cancelledKey;
    private final String completedKey;

    public ReservationEventPublisher(
            @org.springframework.beans.factory.annotation.Autowired(required = false) RabbitTemplate rabbitTemplate,
            @Value("${app.rabbitmq.enabled:false}") boolean enabled,
            @Value("${app.rabbitmq.exchange:location.events}") String exchange,
            @Value("${app.rabbitmq.routing-key.reservation-created:reservation.created}") String createdKey,
            @Value("${app.rabbitmq.routing-key.reservation-confirmed:reservation.confirmed}") String confirmedKey,
            @Value("${app.rabbitmq.routing-key.reservation-cancelled:reservation.cancelled}") String cancelledKey,
            @Value("${app.rabbitmq.routing-key.location-terminee:location.terminee}") String completedKey) {
        this.rabbitTemplate = rabbitTemplate;
        this.enabled = enabled;
        this.exchange = exchange;
        this.createdKey = createdKey;
        this.confirmedKey = confirmedKey;
        this.cancelledKey = cancelledKey;
        this.completedKey = completedKey;
    }

    public void publishCreated(Reservation r) {
        send("ReservationCreated", createdKey, r);
    }

    public void publishConfirmed(Reservation r) {
        send("ReservationConfirmed", confirmedKey, r);
    }

    public void publishCancelled(Reservation r) {
        send("ReservationCancelled", cancelledKey, r);
    }

    public void publishCompleted(Reservation r) {
        send("LocationTerminee", completedKey, r);
    }

    private void send(String eventType, String routingKey, Reservation r) {
        if (!enabled || rabbitTemplate == null) {
            log.debug("RabbitMQ désactivé - événement {} ignoré pour reservationId={}", eventType, r.getId());
            return;
        }
        Map<String, Object> payload = Map.of(
                "eventType", eventType,
                "reservationId", r.getId(),
                "clientId", r.getClientId(),
                "vehicleId", r.getVehicleId(),
                "montant", r.getMontant(),
                "statut", r.getStatut().name()
        );
        try {
            rabbitTemplate.convertAndSend(exchange, routingKey, payload);
            log.info("Événement {} publié sur {} ({})", eventType, exchange, routingKey);
        } catch (AmqpException e) {
            // RabbitMQ en panne : la réservation reste valide
            log.warn("RabbitMQ indisponible, événement {} non publié : {}", eventType, e.getMessage());
        }
    }
}
