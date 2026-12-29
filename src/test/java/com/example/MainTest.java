package com.example;

import org.junit.jupiter.api.Test;
import java.nio.charset.StandardCharsets;
import java.util.List;
import static org.junit.jupiter.api.Assertions.assertEquals;

@org.junit.jupiter.api.Tag("interpreted")
class MainTest {
    @Test void jsonIngestFiltersOnlyZeroQuantity() throws Exception {
        var bytes = new java.io.ByteArrayOutputStream(); var original = System.out;
        try (var out = new java.io.PrintStream(bytes, true, StandardCharsets.UTF_8)) {
            System.setOut(out); Main.main(new String[0]);
        } finally { System.setOut(original); }
        assertEquals(List.of("=== Playground git sample: Jackson JSON ingest ===", "",
                "ingest: {\"symbol\":\"DEMO_A\",\"qty\":-5}", "executed: DEMO_A qty=-5",
                "ingest: {\"symbol\":\"DEMO_B\",\"qty\":10}", "executed: DEMO_B qty=10",
                "ingest: {\"symbol\":\"DEMO_C\",\"qty\":0}",
                "ingest: {\"symbol\":\"DEMO_D\",\"qty\":7}", "executed: DEMO_D qty=7"),
                bytes.toString(StandardCharsets.UTF_8).lines()
                    .filter(line -> !line.matches(".*WARN TopologicallySortedDependencyGraph - FLX-1008:.*")).toList());
    }
}
