package com.example;

// Fluxtion DSL Tutorial Part 9 — JSON ingest with Jackson
//
// Demonstrates: pulling an external Maven dependency (Jackson databind) into
// the playground via the Dependencies panel, then using it inside a Fluxtion
// DSL flow. Click + on the project tree's Dependencies section to see Jackson
// already selected; the runtime pulls the JARs from the curated catalog repo
// and adds them to CheerpJ's classpath before javac runs.
//
// CheerpJ note: bound method references (e.g. System.out::println) can't be
// linked under CheerpJ Java 8 mode. Use explicit lambdas instead:
//   flow.addSink("out", s -> System.out.println(s));

import com.fasterxml.jackson.annotation.JsonProperty;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.telamin.fluxtion.builder.DataFlowBuilder;
import com.telamin.fluxtion.runtime.DataFlow;

public class Main {

    // Jackson POJO. @JsonProperty makes the field discoverable through the
    // public-fields binding strategy without needing a setter; if you prefer
    // the bean-style setter pattern that's fine too.
    public static class Trade {

        @JsonProperty
        public String symbol;

        @JsonProperty
        public int qty;

        @Override
        public String toString() {
            return "Trade[symbol=" + symbol + ", qty=" + qty + "]";
        }
    }

    public static void main(String[] args) throws Exception {
        configureFluxtion();
        System.out.println("=== Playground git sample: Jackson JSON ingest ===");
        System.out.println();

        ObjectMapper mapper = new ObjectMapper();

        DataFlow flow = DataFlowBuilder.subscribe(Trade.class)
            .filter(t -> t.qty != 0)
            .map(t -> "executed: " + t.symbol + " qty=" + t.qty)
            .sink("out")
            .build();
        flow.addSink("out", s -> System.out.println(s));

        // Drive a small batch of JSON-encoded events. In a real deployment
        // these would arrive over HTTP / Kafka / a queue; the same flow code
        // doesn't change.
        String[] payloads = {
            "{\"symbol\":\"AAPL\",\"qty\":-5}",
            "{\"symbol\":\"MSFT\",\"qty\":10}",
            "{\"symbol\":\"GOOG\",\"qty\":0}",
            "{\"symbol\":\"NVDA\",\"qty\":7}",
        };

        for (String json : payloads) {
            System.out.println("ingest: " + json);
            Trade t = mapper.readValue(json, Trade.class);
            flow.onEvent(t);
        }
    }

    private static void configureFluxtion() {
        // Endpoint config — production replaces with Vite-injected env vars.
        System.setProperty("fluxtion.remote.host", "localhost");
        System.setProperty("fluxtion.remote.port", "8080");
        System.setProperty("fluxtion.remote.sourcePath", "/generate-source");
        System.setProperty("fluxtion.sourceGeneratorId", "remote-http");
        System.setProperty("fluxtion.modelGeneratorId", "remote-http");
        System.setProperty("fluxtion.serialization.format", "java");
        System.setProperty("fluxtion.suppressApiKeyWarning", "true");
    }
}
