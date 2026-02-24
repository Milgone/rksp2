package ru.rksp.Kondrya.service;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import ru.rksp.Kondrya.repository.OrderRepository;

@Service
public class EventService {

    @Autowired
    private OrderRepository orderRepository;

    @Autowired
    private EventProcessorService eventProcessorService;

    public long getEventCount() {
        return orderRepository.count();
    }

    public void recordEventCount() {
        long count = getEventCount();
        eventProcessorService.saveCountToClickHouse(count);
    }
}
