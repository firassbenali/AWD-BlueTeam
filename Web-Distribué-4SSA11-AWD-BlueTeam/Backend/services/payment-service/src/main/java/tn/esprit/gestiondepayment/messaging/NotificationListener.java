package tn.esprit.gestiondepayment.messaging;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Component;

/** Consumer : reçoit les messages RabbitMQ et affiche une notification dans la console. */
@Component
@ConditionalOnProperty(name = "app.rabbitmq.enabled", havingValue = "true")
public class NotificationListener {

    private static final Logger log = LoggerFactory.getLogger(NotificationListener.class);

    @RabbitListener(queues = "${app.rabbitmq.queue.reservation}")
    public void onReservationEvent(ReservationEvent event) {
        log.info("[NOTIFICATION] {} : reservation={} client={} vehicule={} montant={} statut={}",
                event.eventType(), event.reservationId(), event.clientId(),
                event.vehicleId(), event.montant(), event.statut());
    }

    @RabbitListener(queues = "${app.rabbitmq.queue.user}")
    public void onUtilisateurInscrit(UtilisateurInscritEvent event) {
        log.info("[NOTIFICATION] UtilisateurInscrit : id={} nom={} {} role={}",
                event.userId(), event.prenom(), event.nom(), event.role());
    }
}
