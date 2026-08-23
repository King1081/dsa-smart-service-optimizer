package com.ug.dsaproject.benchmark;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

import java.io.BufferedReader;
import java.io.File;
import java.io.FileReader;
import java.util.ArrayList;
import java.util.List;

class PerformanceBenchmarkTest {

    @Test
    void exportToCsvWritesHeaderAndRows() throws Exception {
        PerformanceBenchmark bench = new PerformanceBenchmark();
        List<PerformanceBenchmark.RunResult> results = new ArrayList<>();
        results.add(new PerformanceBenchmark.RunResult("algo1", 100, 50));
        results.add(new PerformanceBenchmark.RunResult("algo1", 200, 120));

        File tmp = File.createTempFile("bench", ".csv");
        tmp.deleteOnExit();

        bench.exportToCsv(results, tmp.getAbsolutePath());

        try (BufferedReader br = new BufferedReader(new FileReader(tmp))) {
            String header = br.readLine();
            assertEquals("label,input_size,millis", header);
            String r1 = br.readLine();
            assertEquals("algo1,100,50", r1);
            String r2 = br.readLine();
            assertEquals("algo1,200,120", r2);
            assertNull(br.readLine());
        }
    }
}
