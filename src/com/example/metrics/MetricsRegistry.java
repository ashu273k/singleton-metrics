package com.example.metrics;

import java.io.Serial;
import java.io.Serializable;
import java.util.Collections;
import java.util.HashMap;
import java.util.Map;

/**
 * INTENTION: Global metrics registry (should be a Singleton).
 *
 * CURRENT STATE (BROKEN ON PURPOSE):
 * - Constructor is public -> anyone can create instances.
 * - getInstance() is lazy but NOT thread-safe -> can create multiple instances.
 * - Reflection can call the constructor to create more instances.
 * - Serialization can create a new instance when deserialized.
 *
 * TODO (student):
 *  1) Make it a proper lazy, thread-safe singleton (private ctor)
 *  2) Block reflection-based multiple construction
 *  3) Preserve singleton on serialization (readResolve)
 */
public class MetricsRegistry implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    // Static holder idiom: lazy, thread-safe, no synchronization overhead
    private static class Holder {
        private static final MetricsRegistry INSTANCE = new MetricsRegistry();
    }

    private final Map<String, Long> counters = new HashMap<>();

    // Flag to detect reflection attacks
    private static boolean instanceCreated = false;

    // Private constructor — blocks reflection-based second construction
    private MetricsRegistry() {
        if (instanceCreated) {
            throw new RuntimeException("Cannot create a second instance — use getInstance()");
        }
        instanceCreated = true;
    }

    // Thread-safe lazy initialization via the class-loader guarantee
    public static MetricsRegistry getInstance() {
        return Holder.INSTANCE;
    }

    public synchronized void setCount(String key, long value) {
        counters.put(key, value);
    }

    public synchronized void increment(String key) {
        counters.put(key, getCount(key) + 1);
    }

    public synchronized long getCount(String key) {
        return counters.getOrDefault(key, 0L);
    }

    public synchronized Map<String, Long> getAll() {
        return Collections.unmodifiableMap(new HashMap<>(counters));
    }

    // Preserve singleton across serialization/deserialization
    @Serial
    private Object readResolve() {
        return getInstance();
    }
}
