package tn.esprit.gestiondepayment.messaging;

import org.springframework.amqp.core.Binding;
import org.springframework.amqp.core.BindingBuilder;
import org.springframework.amqp.core.Queue;
import org.springframework.amqp.core.TopicExchange;
import org.springframework.amqp.support.converter.JacksonJsonMessageConverter;
import org.springframework.amqp.support.converter.MessageConverter;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * Consumer : déclare les queues de Payment et les relie à l'exchange "location.events"
 * utilisé par user-service et reservation-service.
 */
@Configuration
@ConditionalOnProperty(name = "app.rabbitmq.enabled", havingValue = "true")
public class RabbitMQConfig {

    @Bean
    public TopicExchange locationEventsExchange(@Value("${app.rabbitmq.exchange}") String exchange) {
        return new TopicExchange(exchange, true, false);
    }

    @Bean
    public Queue reservationQueue(@Value("${app.rabbitmq.queue.reservation}") String name) {
        return new Queue(name, true);
    }

    @Bean
    public Queue userQueue(@Value("${app.rabbitmq.queue.user}") String name) {
        return new Queue(name, true);
    }

    /** reservation.created, reservation.confirmed, reservation.cancelled */
    @Bean
    public Binding reservationBinding(Queue reservationQueue, TopicExchange locationEventsExchange) {
        return BindingBuilder.bind(reservationQueue).to(locationEventsExchange).with("reservation.*");
    }

    @Bean
    public Binding locationTermineeBinding(Queue reservationQueue, TopicExchange locationEventsExchange) {
        return BindingBuilder.bind(reservationQueue).to(locationEventsExchange).with("location.terminee");
    }

    @Bean
    public Binding userBinding(Queue userQueue, TopicExchange locationEventsExchange) {
        return BindingBuilder.bind(userQueue).to(locationEventsExchange).with("user.registered");
    }

    @Bean
    public MessageConverter jsonMessageConverter() {
        return new JacksonJsonMessageConverter();
    }
}
