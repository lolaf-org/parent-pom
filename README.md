# lolaf-parent

The parent POM of the lolaf-org Maven projects. It holds what they used to repeat: plugin and test library
versions, the jar, sources and javadoc setup, the license header check and the release to Maven Central.

## Using it

In the project's root POM:

```xml
<parent>
    <groupId>org.lolaf</groupId>
    <artifactId>lolaf-parent</artifactId>
    <version>1.0.0</version>
    <relativePath />
</parent>
```

The root POM then declares only what is its own:

- its coordinates, `name`, `description`, `url`, `inceptionYear`, `scm`, `issueManagement` and `modules`;
- `maven.compiler.release`, the Java version its jars target;
- `project.build.outputTimestamp`: the parent sets none, and maven-release-plugin moves the one in the POM it
  releases;
- `sonar.projectKey` and `sonar.coverage.jacoco.xmlReportPaths`;
- the versions of its own libraries and its dependencies;
- the modules that stay off Maven Central, see below.

The repository needs a `.mvn` directory and a `LICENSE.txt` at its root: `LICENSE.txt` is copied into every jar
from the directory that holds `.mvn`, and the license header check runs from it.

### The license header check

The check runs by itself from the directory that holds `.mvn`, over every module. It skips build and
documentation files (`pom.xml`, `*.md`, `*.txt`, `*.yml`, `*.sh`, `*.json`, `*.html`, `*.ini`, `.env`,
`.env.example`, `.mvn`) and the resources directories. A project with more to skip adds to the list in its root, under `pluginManagement`.
`combine.children="append"` is required: without it the project's list replaces the common one.

```xml
<plugin>
    <groupId>com.mycila</groupId>
    <artifactId>license-maven-plugin</artifactId>
    <configuration>
        <licenseSets>
            <licenseSet>
                <excludes combine.children="append">
                    <exclude>**/src/main/docker/conf/**</exclude>
                </excludes>
            </licenseSet>
        </licenseSets>
    </configuration>
</plugin>
```

The header text is in the parent. Its owner is the organization name and its year is `copyright.year`, which
defaults to the project's `inceptionYear`. A project whose files say `Copyright © 2024-2026 Lolaf.org` sets
`copyright.year` to `2024-2026` and keeps `inceptionYear` a single year: javadoc prints `inceptionYear` as the
start of a range that ends this year.

### What stays off Maven Central

Every module is published unless the root lists it, under `pluginManagement`:

```xml
<plugin>
    <groupId>org.sonatype.central</groupId>
    <artifactId>central-publishing-maven-plugin</artifactId>
    <configuration>
        <excludeArtifacts>
            <excludeArtifact>library-benchmarks</excludeArtifact>
        </excludeArtifacts>
    </configuration>
</plugin>
```

The project needs no `release` profile of its own: `-P release` activates the parent's.

## What every module gets

- **Dependencies**: Lombok (`provided`), JUnit Jupiter, AssertJ, Mockito and Awaitility (`test`).
- **Managed versions**, to declare without a `<version>`: SLF4J (`slf4j-api`, `slf4j-simple`), `slf4j-test`,
  JSpecify, JMH, `mockito-junit-jupiter`, picocli, `micrometer-core`.
- **A jar** with `Implementation-*` and `Specification-*` manifest entries, `Automatic-Module-Name` and
  `META-INF/LICENSE.txt`, plus a sources jar and a javadoc jar built from the delomboked sources.
- **Tests** run with Mockito loaded as an agent and JaCoCo recording coverage.
- **Checks**: Maven 3.6.3 or newer, the JDK range, and no SNAPSHOT dependency in a release.
- **Plugin versions** for everything the projects use, including the Spring Boot plugin.

## Properties

| property | default | set it to |
|---|---|---|
| `maven.compiler.release` | none | the Java version the jars target, in the root. A project that compiles against JDK internals sets `maven.compiler.source` and `maven.compiler.target` instead |
| `enforcer.jdk.version` | `[17,)` | the JDKs the build accepts |
| `copyright.year` | `${project.inceptionYear}` | the year or years in the license header |
| `automatic.module.name` | `org.lolaf.MODULE.NAME.NOT.SET` | the module name, in each published module |
| `surefire.argLine.project` | empty | JVM flags for every test of the project, in the root |
| `surefire.argLine.extra` | empty | JVM flags for one module's tests |
| `release.projectArguments` | `-T1C` | the arguments of the builds maven-release-plugin forks: keep `-T1C` when adding to it, e.g. `-T1C -P-some-profile`, or drop it to release with a sequential build |
| `delombok.skip` | `false` | `true` in a module with no Lombok, with `javadoc.delomboked.sources` set to `${project.basedir}/src/main/java` |

A module never declares a surefire `<argLine>` of its own: it would drop the Mockito agent and the project's
flags. A module without `src/main/java` needs nothing: delombok is unbound there.

To move a version for one project or one module, redeclare its property, for example
`<junit.version>5.14.4</junit.version>` for tests that run on Java 11.

`spring-boot.version` is a property only. A project that uses Spring Boot imports `spring-boot-dependencies`
itself, and decides where it sits relative to `junit-bom`. The managed `micrometer-core` wins over the version
Spring Boot brings: set `micrometer.version` to Spring Boot's if the two differ.

## Building

```bash
./mvnw clean verify
```

This also builds the project under [`src/it/lolaf-parent-consumer`](src/it/lolaf-parent-consumer), which inherits the parent the way a real
project does, and checks its jars. To try a change on a real project, `./mvnw install` and point that project's
`<parent>` at the SNAPSHOT.

## Releasing, and reaching the projects

A release goes through the `release` workflow, like the libraries. Each project then receives the new version
as one Dependabot pull request on its `<parent>`, merged automatically once its build passes. That build does not
run the `release` profile, so start a project's next release with `dryRun`.

A change that makes a project edit its POM is a major version.

## License

[Apache License 2.0](LICENSE.txt)
