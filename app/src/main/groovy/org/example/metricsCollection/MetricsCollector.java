package org.example.metricsCollection;

import io.micrometer.core.instrument.Counter;
import io.micrometer.core.instrument.MeterRegistry;
import io.micrometer.core.instrument.Timer;

import java.time.Duration;
import java.util.HashMap;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

public class MetricsCollector {
    private MeterRegistry registry;
    private Map<String, Map<String, Timer>> userResponseTimers = new ConcurrentHashMap<>();
    private Map<String, Map<String, Counter>> userErrorCounters = new ConcurrentHashMap<>();

    // Maintain custom total time and count
    private Map<String, Map<String, Double>> userTotalResponseTimes = new ConcurrentHashMap<>();
    private Map<String, Map<String, Long>> userResponseCounts = new ConcurrentHashMap<>();

    public MetricsCollector(MeterRegistry registry) {
        this.registry = registry;
    }

    public void logResponseTime(int userId, String requestType, long responseTime) {
        String userIdKey = String.valueOf(userId);
        Map<String, Timer> responseTimers = userResponseTimers.computeIfAbsent(userIdKey, uId -> new ConcurrentHashMap<>());

        Timer timer = responseTimers.computeIfAbsent(requestType, rt -> Timer.builder("http.response.time")
                .tag("user", userIdKey)
                .tag("type", rt)
                .description("Response time for " + rt + " request")
                .register(registry));

        // Record response time in the timer
        timer.record(Duration.ofMillis(responseTime)); // Recording time for Micrometer

        // Maintain total response time and count manually
        userTotalResponseTimes.computeIfAbsent(userIdKey, k -> new ConcurrentHashMap<>())
                .merge(requestType, (double) responseTime, Double::sum);

        userResponseCounts.computeIfAbsent(userIdKey, k -> new ConcurrentHashMap<>())
                .merge(requestType, 1L, Long::sum);
    }

    public void logError(int userId, String requestType) {
        Map<String, Counter> errorCounters = userErrorCounters.computeIfAbsent(String.valueOf(userId), uid -> new ConcurrentHashMap<>());

        Counter counter = errorCounters.computeIfAbsent(requestType, rt -> Counter.builder("http.error.count")
                .tag("type", rt)
                .description("Error count for " + rt + " requests")
                .register(registry));
        counter.increment();
    }

    public Map<String, Map<String, Double>> getAvgResponseTimes() {
        Map<String, Map<String, Double>> averages = new HashMap<>();

        for (String userId : userTotalResponseTimes.keySet()) {
            Map<String, Double> userAverage = new HashMap<>();
            Map<String, Double> totals = userTotalResponseTimes.get(userId);
            Map<String, Long> counts = userResponseCounts.getOrDefault(userId, Map.of());
            for (String requestType : totals.keySet()) {
                double totalResponseTime = totals.get(requestType);
                long count = counts.getOrDefault(requestType, 0L);
                double averageTime = count > 0 ? totalResponseTime / count : 0.0;

                userAverage.put(requestType, averageTime);
            }
            averages.put(userId, userAverage);
        }
        return averages;
    }
}
