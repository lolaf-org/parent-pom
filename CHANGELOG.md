# Changelog

All notable changes to this project are recorded here, in the format of
[Keep a Changelog](https://keepachangelog.com/en/1.1.0/). This project adheres to
[Semantic Versioning](https://semver.org/spec/v2.0.0.html): a change that makes a project edit its POM is a
major version.

Each released version needs its own `## [x.y.z] - YYYY-MM-DD` heading here **before** the release is
cut: the release workflow refuses to run without one, and the GitHub Release for the tag is created
with that section as its body. Write it in the commit that precedes the release, together with the
matching `[x.y.z]:` link definition at the foot of the file.

## [Unreleased]

### Added

- `micrometer-core` is a managed version: declare it without a `<version>`. In a project that imports
  `spring-boot-dependencies`, this version wins over Spring Boot's. Set `micrometer.version` to change it.

## [1.0.0] - 2026-12-06

### Added

- The parent POM for the lolaf-org Maven projects, `org.lolaf:lolaf-parent`. A project that inherits it gets
  the plugin and test library versions, Lombok and the test libraries as dependencies, jars with a manifest and
  the license file, sources and javadoc jars, the license header check and the `release` profile for Maven
  Central. The [README](README.md) lists what a project still declares and the properties it can set.

[1.0.0]: https://github.com/lolaf-org/parent-pom/releases/tag/v1.0.0
