package ru.rksp.Kondrya.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import ru.rksp.Kondrya.model.Event;
import ru.rksp.Kondrya.service.EventService;

@RestController
@RequestMapping("/api/v1")
@Tag(name = "Events API", description = "API для обработки событий")
public class EventController {

    @Autowired
    private EventService eventService;

    @PostMapping("/events")
    @Operation(
            summary = "Создать событие",
            description = "Получает событие и отправляет его в RabbitMQ очередь events.raw"
    )
    @ApiResponse(
            responseCode = "202",
            description = "Событие успешно принято и отправлено в очередь",
            content = @Content(schema = @Schema(implementation = Event.class))
    )
    @ApiResponse(
            responseCode = "400",
            description = "Некорректные данные события"
    )
    public ResponseEntity<String> createEvent(@RequestBody Event event) {
        try {
            eventService.publishEvent(event);
            return ResponseEntity.status(HttpStatus.ACCEPTED).body("Event accepted and sent to queue");
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body("Error processing event: " + e.getMessage());
        }
    }
}
