package ru.rksp.Kondrya.listener;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.DeserializationFeature;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import ru.rksp.Kondrya.model.RawCarEvent;
import ru.rksp.Kondrya.repository.RawCarEventRepository;
import java.time.LocalDateTime;
import java.util.Map;

@Service
public class EventListener {

    @Autowired
    private RawCarEventRepository rawCarEventRepository;

    private final ObjectMapper objectMapper = new ObjectMapper();

    public EventListener() {
        objectMapper.configure(DeserializationFeature.FAIL_ON_UNKNOWN_PROPERTIES, false);
    }

    @RabbitListener(queues = "${rabbitmq.queue.name}")
    public void processEvent(String message) {
        try {
            Map<String, Object> eventMap = objectMapper.readValue(message, Map.class);
            
            String identifier = (String) eventMap.get("id");
            Object payloadObj = eventMap.get("payload");
            
            if (payloadObj instanceof Map) {
                Map<String, Object> payload = (Map<String, Object>) payloadObj;
                
                String carNumber = (String) payload.get("carNumber");
                String brand = (String) payload.get("brand");
                String model = (String) payload.get("model");
                Integer yearOfRelease = ((Number) payload.get("yearOfRelease")).intValue();
                LocalDateTime eventDate = LocalDateTime.parse((String) payload.get("eventDate"));
                
                RawCarEvent event = new RawCarEvent(
                        identifier,
                        carNumber,
                        brand,
                        model,
                        yearOfRelease,
                        eventDate
                );
                
                rawCarEventRepository.save(event);
            }
        } catch (Exception e) {
            System.err.println("Ошибка при обработке события: " + e.getMessage());
            e.printStackTrace();
            throw new RuntimeException("Error processing event from RabbitMQ", e);
        }
    }
}
