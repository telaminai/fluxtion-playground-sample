# tutorial-9-json-ingest-with-jackson

Exported from the [Fluxtion Web playground](https://fluxtion.dev/play).

## Build and run

```bash
mvn package
mvn exec:java -Dexec.mainClass=com.example.Main
```

Requires **JDK 17+** (Fluxtion 0.9.32 runtime requires Java 17 since it bundles
agrona 2.x). No `--add-opens` flags are needed.


### Runtime shape: in-process DSL

`Main.java` constructs and runs its DataFlow in-process via
`DataFlowBuilder...build()`. No AOT-generated `Processor.java` is shipped or
needed — `fluxtion-builder` builds the dispatch graph at runtime.


## What is Fluxtion?

Fluxtion turns your event-handler classes into a deterministic, AOT-generated event
processor. See the [Tutorial Part 1](https://telaminai.github.io/fluxtion/getting-started/tutorial-part-1/) for the DSL primer.

---

This project was exported from a Fluxtion Web playground session. Re-open the
playground to keep iterating on the design visually.
