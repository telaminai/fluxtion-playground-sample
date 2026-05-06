# fluxtion-playground-sample

A small Fluxtion project — **Tutorial 9 (JSON ingest with Jackson)** — that
was authored in the [Fluxtion Web playground](https://fluxtion.dev/play),
exported as a runnable Maven project, then pushed here. It exists to
demonstrate the playground's round-trip workflow: you can edit it locally
with whatever tooling you like and then continue iterating in the
playground without losing context.

## What it does

`Main.java` declares a Jackson-annotated `Trade` POJO, ingests four
JSON-encoded payloads, and pushes each parsed `Trade` through a Fluxtion
DSL flow that filters out zero-quantity events and prints the rest:

```
ingest: {"symbol":"AAPL","qty":-5}
executed: AAPL qty=-5
ingest: {"symbol":"MSFT","qty":10}
executed: MSFT qty=10
ingest: {"symbol":"GOOG","qty":0}
ingest: {"symbol":"NVDA","qty":7}
executed: NVDA qty=7
```

Two pieces working together: **Jackson** to deserialise inbound payloads
at the edge, and a **`DataFlowBuilder`** in-process flow for the
filter / map / sink pipeline. Both are declared in `pom.xml` —
`fluxtion-builder` builds the dispatch graph at JVM start, no AOT
SourceGenerator round-trip required for this shape.

## Round-trip with the playground

The whole point of this repo is the four-step loop:

1. **Design** — open the playground, pick a starting point (or build from
   scratch), iterate visually until it does what you want.
2. **Export** — click **Download** in the playground menu. You get a
   `<title>.zip` containing `pom.xml` + `src/main/java/<pkg>/...` +
   `README.md` (this file is the auto-generated stub of that, rewritten
   manually). Unzip somewhere, `git init`, push to a new GitHub repo —
   exactly how this repo was created.
3. **Edit locally** — your normal IDE, terminal, AI assistant, whatever.
   `mvn package` and `mvn exec:java -Dexec.mainClass=com.example.Main`
   to verify locally. Commit and push as usual.
4. **Reload in the playground** — open the playground's **From GitHub**
   sidebar panel, paste the repo URL (`telaminai/fluxtion-playground-sample`,
   `https://github.com/telaminai/fluxtion-playground-sample`, or a
   `tree/<branch>` URL), click **Load**. The playground re-reads
   `pom.xml`, walks `src/main/java/`, reverse-engineers selected
   dependencies (Jackson here) from the pom, and renders this README on
   the About tab.

The recents list at the bottom of the panel keeps every repo you've loaded;
right-click any entry for the standard browser context menu (open in tab,
copy link).

## Build and run locally

```bash
mvn package
mvn exec:java -Dexec.mainClass=com.example.Main
```

**Requires JDK 17+** — the Fluxtion runtime ships with agrona 2.x, which
requires Java 17. No `--add-opens` flags needed.

## Layout

```
.
├── pom.xml                                   ← Maven build + dep declarations
├── README.md                                 ← this file
└── src/main/java/com/example/Main.java       ← the fiddle's source, package-rooted
```

The playground stores files at flat paths (`Main.java`); export adds the
`src/main/java/<package>/` prefix so Maven sees a conforming layout.
On reload, the playground strips the prefix back off — you write Java
freely in the playground and on disk; the layout shim is invisible.

## What is Fluxtion?

Fluxtion turns event-handler classes into a deterministic, AOT-generated
event processor. The DSL form (used here) builds the dispatch graph
in-process at JVM start; the imperative form
(`Fluxtion.compile(c -> c.addNode(...))`) generates a strongly-typed
Processor source via the SourceGenerator SPI. See
[Tutorial Part 1](https://telaminai.github.io/fluxtion/getting-started/tutorial-part-1/)
for the DSL primer and the
[alternative comparisons](https://telaminai.github.io/fluxtion/reference/alternative-comparisons/)
page for how Fluxtion compares to Kafka Streams, Flink, RxJava, and
Akka Streams.
