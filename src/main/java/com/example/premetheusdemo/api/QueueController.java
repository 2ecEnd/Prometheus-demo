package com.example.premetheusdemo.api;

import com.example.premetheusdemo.services.interfaces.QueueService;
import io.micrometer.core.instrument.Counter;
import io.micrometer.core.instrument.DistributionSummary;
import io.micrometer.core.instrument.MeterRegistry;
import io.micrometer.core.instrument.Timer;
import org.springframework.web.bind.annotation.*;

import java.time.Duration;

@RestController
@RequestMapping("/queue")
public class QueueController {

    private final QueueService queueService;
    private final MeterRegistry meterRegistry;

    private final Counter requestsTotal;
    private final Timer requestTimer;
    private final DistributionSummary responseSizeSummary;

    public QueueController(
            QueueService queueService,
            MeterRegistry registry
    ) {
        this.queueService = queueService;
        meterRegistry = registry;

        requestsTotal = Counter.builder("requests.total")
                .description("Total number of created orders")
                .register(meterRegistry);

        requestTimer = Timer.builder("requests")
                .description("Processing time of HTTP requests")
                .publishPercentiles(0.5, 0.95, 0.99)
                .percentilePrecision(2)
                .serviceLevelObjectives(
                        Duration.ofMillis(1),
                        Duration.ofMillis(5),
                        Duration.ofMillis(10),
                        Duration.ofMillis(50),
                        Duration.ofMillis(100)
                )
                .distributionStatisticExpiry(Duration.ofMinutes(5))
                .register(meterRegistry);

        responseSizeSummary = DistributionSummary.builder("response.size")
                .description("Size of responses")
                //.publishPercentileHistogram(true)
                //.minimumExpectedValue(1.0)
                //.maximumExpectedValue(16.0)
                .baseUnit("bytes")
                .serviceLevelObjectives(
                        1,
                        2,
                        3,
                        4,
                        5,
                        6
                )
                .register(meterRegistry);
    }

    @GetMapping
    public Integer pollElement() {
        requestsTotal.increment();

        Timer.Sample sample = Timer.start(meterRegistry);
        var result = queueService.pollElement();
        sample.stop(requestTimer);

        responseSizeSummary.record(result.toString().length());

        return result;
    }

    @PostMapping
    public Boolean offerElement(@RequestBody Integer element) {
        requestsTotal.increment();

        Timer.Sample sample = Timer.start(meterRegistry);
        var result = queueService.offerElement(element);
        sample.stop(requestTimer);

        responseSizeSummary.record(result.toString().length());

        return result;
    }
}