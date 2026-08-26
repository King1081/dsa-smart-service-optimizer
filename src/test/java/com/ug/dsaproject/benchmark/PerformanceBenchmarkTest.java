package com.ug.dsaproject.benchmark;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

import java.io.BufferedReader;
import java.io.File;
import java.io.FileReader;
import java.util.concurrent.atomic.AtomicInteger;

class PerformanceBenchmarkTest {

    @Test
    void timeMeasuresRunnableExecution() {
        PerformanceBenchmark bench = new PerformanceBenchmark();

        double duration = bench.time(() -> {
            long sum = 0;
            for (int i = 0; i < 10_000; i++) {
                sum += i;
            }
            assertTrue(sum >= 0);
        });

        assertTrue(duration >= 0.0);
    }

    @Test
    void timeRunsPerformsWarmupAndReturnsMetrics() {
        PerformanceBenchmark bench = new PerformanceBenchmark();
        AtomicInteger invocations = new AtomicInteger();

        PerformanceBenchmark.BenchmarkResult result = bench.timeRuns("algo1", 100, 3, invocations::incrementAndGet);

        assertEquals(4, invocations.get());
        assertEquals("algo1", result.algorithmName);
        assertEquals(100, result.inputSize);
        assertTrue(result.minTimeMs >= 0.0);
        assertTrue(result.maxTimeMs >= result.minTimeMs);
        assertTrue(result.avgTimeMs >= result.minTimeMs);
    }

    @Test
    void exportToCsvWritesHeaderAndRows() throws Exception {
        PerformanceBenchmark bench = new PerformanceBenchmark();

        bench.timeRuns("algo1", 100, 2, () -> {
            long value = 0;
            for (int i = 0; i < 1_000; i++) {
                value += i;
            }
            assertTrue(value >= 0);
        });

        File tmp = File.createTempFile("bench", ".csv");
        tmp.deleteOnExit();

        bench.exportToCsv(tmp.getAbsolutePath());

        try (BufferedReader br = new BufferedReader(new FileReader(tmp))) {
            String header = br.readLine();
            assertEquals("Algorithm,InputSize,MinTime_ms,MaxTime_ms,AvgTime_ms", header);
            String r1 = br.readLine();
            assertNotNull(r1);
            assertTrue(r1.startsWith("algo1,100,"));
            assertNull(br.readLine());
        }
    }
}
