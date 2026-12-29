# fluxtion-playground-sample

A small Fluxtion project — **Tutorial 9 (JSON ingest with Jackson)** — that
was authored in the [Fluxtion Web playground](https://fluxtion.dev/play),
exported as a runnable Maven project, then pushed here. It exists to
demonstrate the playground's round-trip workflow: you can edit it locally
with whatever tooling you like and then continue iterating in the
playground without losing context.

## What it does

`Trade.java` declares a Jackson-annotated POJO; `Main.java`, ingests four
JSON-encoded payloads, and pushes each parsed `Trade` through a Fluxtion
DSL flow that filters out zero-quantity events and prints the rest:

```
ingest: {"symbol":"DEMO_A","qty":-5}
executed: DEMO_A qty=-5
ingest: {"symbol":"DEMO_B","qty":10}
executed: DEMO_B qty=10
ingest: {"symbol":"DEMO_C","qty":0}
ingest: {"symbol":"DEMO_D","qty":7}
executed: DEMO_D qty=7
```

Two pieces working together: **Jackson** to deserialise inbound payloads
at the edge, and a **`DataFlowBuilder`** in-process flow for the
filter / map / sink pipeline. Both are declared in `pom.xml` —
`DataFlowBuilder.build()` creates an interpreted processor at JVM start. It still
needs the compiler's model-building service and a compiler sign-in. This sample
does not generate reusable Java; AOT generation/reuse is a different workflow.
No endpoint, token or bypass is hard-coded in the application.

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

**The default build is signed-out and makes no compiler/model-service calls.** It
compiles the sample and checks documentation markers. It excludes the interpreted
output test, so browsing and building do not spend model-service allowance.

```bash
mvn clean package
mvn package
```

Opt in to the output test with `-Pcheck-interpreted`: **one model-building call per
test run**. Launching Main separately makes another model-building call. Sign in
only when you intend to run one of these service-dependent checks:

```bash
mvn fluxtion:login
mvn -Pcheck-interpreted test
mvn exec:java -Dexec.mainClass=com.example.Main
```

**Requires JDK 21.** The POM is the single source of version pins: BOM 1.1.0
selects runtime/API 1.2.0 and compiler 1.1.0; the compiler Maven plugin is 1.3.5.
The opt-in output check runs the same interpreted flow; default `mvn test` does not
need compiler sign-in. No audit file or connector is used by this sample.

## Layout

```
.
├── pom.xml                                   ← Maven build + dep declarations
├── README.md                                 ← this file
├── src/main/java/com/example/Main.java       ← JSON driver and flow
├── src/main/java/com/example/Trade.java      ← Jackson event POJO
└── src/test/java/com/example/MainTest.java   ← exact output check
```

The playground stores files at flat paths (`Main.java`); export adds the
`src/main/java/<package>/` prefix so Maven sees a conforming layout.
On reload, the playground strips the prefix back off — you write Java
freely in the playground and on disk; the layout shim is invisible.

## What is Fluxtion?

Fluxtion turns event-handler classes into a deterministic, AOT-generated
event processor. The DSL form (used here) builds the dispatch graph
through the compiler model service at JVM start; the imperative form
(`Fluxtion.compile(c -> c.addNode(...))`) generates a strongly-typed
Processor source via the SourceGenerator SPI. See
[Tutorial Part 1](https://telaminai.github.io/fluxtion/getting-started/tutorial-part-1/)
for the DSL primer and the
[alternative comparisons](https://telaminai.github.io/fluxtion/reference/alternative-comparisons/)
page for how Fluxtion compares to Kafka Streams, Flink, RxJava, and
Akka Streams.
