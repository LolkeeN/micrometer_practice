package com.vasyl.practice.micrometer;

import io.micrometer.core.instrument.Counter;
import io.micrometer.core.instrument.MeterRegistry;
import io.micrometer.core.instrument.Timer;
import io.micrometer.core.instrument.simple.SimpleMeterRegistry;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.Random;
import java.util.concurrent.TimeUnit;

public class MetricGenerator {

    private static MeterRegistry meterRegistry = new SimpleMeterRegistry();

    public static void main(String[] args) throws InterruptedException {
        Random random = new Random();

        Counter allCalls = meterRegistry.counter("counter1", "tag", "value");
        Counter failures = meterRegistry.counter("counter2", "tag", "value");

        Timer timer = meterRegistry.timer("timer1");

        Integer gauge = meterRegistry.gauge("gauge1", random.nextInt(100000, 1000000));

        long start = System.currentTimeMillis();
        for (int i = 0; i < random.nextInt(1000, 10_000); i++) {
            allCalls.increment();

            if (random.nextBoolean()) {
                if (random.nextBoolean()) {
                    Thread.sleep(10);
                }
                failures.increment();
            }

        }

        long processingTime = System.currentTimeMillis() - start;
        timer.record(processingTime, TimeUnit.MILLISECONDS);

        System.out.printf("All calls: %s%n", allCalls.count());
        System.out.printf("Failure calls: %s%n", failures.count());
        System.out.printf("Succeed calls: %s%n", allCalls.count() - failures.count());

        System.out.printf("Processing time: %s%n", processingTime);

        timer.record(10_000, TimeUnit.MILLISECONDS);
        System.out.printf("Total time inside timer: %s%n", timer.totalTime(TimeUnit.MILLISECONDS));
        System.out.printf("Gauge value: %s%n", gauge);
    }
}
