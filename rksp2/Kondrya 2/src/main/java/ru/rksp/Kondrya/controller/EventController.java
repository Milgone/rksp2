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
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import ru.rksp.Kondrya.dto.EventCountResponse;
import ru.rksp.Kondrya.service.EventService;

@RestController
@RequestMapping("/api/v1/events")
@Tag(name = "Events Processing API", description = "API для обработки и подсчета событий")
public class EventController {

    @Autowired
    private EventService eventService;

    @PostMapping("/count")
    @Operation(
            summary = "Подсчитать события",
            description = "Получает количество событий из PostgreSQL и записывает в ClickHouse"
    )
    @ApiResponse(
            responseCode = "200",
            description = "Успешно получено количество событий и записано в ClickHouse",
            content = @Content(schema = @Schema(implementation = EventCountResponse.class))
    )
    @ApiResponse(
            responseCode = "500",
            description = "Ошибка при обработке"
    )
    public ResponseEntity<EventCountResponse> getEventCount() {
        try {
            long count = eventService.getEventCount();
            eventService.recordEventCount();
            
            EventCountResponse response = new EventCountResponse(count, "Events counted and recorded");
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(new EventCountResponse(0, "Error: " + e.getMessage()));
        }
    }
}
