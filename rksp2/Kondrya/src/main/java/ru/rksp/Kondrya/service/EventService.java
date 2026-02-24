package ru.rksp.Kondrya.service;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import ru.rksp.Kondrya.model.Event;

@Service
public class EventService {

    @Autowired
    private RabbitTemplate rabbitTemplate;

    private final ObjectMapper objectMapper = new ObjectMapper();

    public void publishEvent(Event event) {
        try {
            rabbitTemplate.convertAndSend("events.raw", event);
        } catch (Exception e) {
            throw new RuntimeException("Error publishing event to RabbitMQ", e);
        }
    }
}
