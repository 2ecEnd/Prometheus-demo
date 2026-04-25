package com.example.premetheusdemo.services.implementations;

import com.example.premetheusdemo.services.interfaces.QueueService;
import io.micrometer.core.instrument.Gauge;
import io.micrometer.core.instrument.MeterRegistry;
import org.springframework.stereotype.Service;

import java.util.LinkedList;
import java.util.Queue;

@Service
public class DefaultQueueService implements QueueService {

    private static final Queue<Integer> queue = new LinkedList<>();

    public DefaultQueueService(MeterRegistry registry) {
        Gauge.builder("queue.size", queue, Queue::size)
                .description("Current count of elements in queue")
                //.strongReference(true)
                .register(registry);
    }

    @Override
    public Integer pollElement() {
        try {
            Thread.sleep(5);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            return -1;
        }

        return queue.poll();
    }

    @Override
    public Boolean offerElement(Integer element) {
        return queue.offer(element);
    }
}
