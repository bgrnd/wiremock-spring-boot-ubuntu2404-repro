# wiremock-spring-boot ubuntu-24.04 (20260513.135+) regression repro

Minimal reproduction for [actions/runner-images#14136](https://github.com/actions/runner-images/issues/14136).

## Summary

Spring Boot 3.4.3 integration test using `wiremock-spring-boot:3.9.0` to override an HTTP-client base URL through a `@ConfigurationProperties` bean.

- Passes on `ubuntu-22.04`
- Fails on `ubuntu-latest` / `ubuntu-24.04` since image `20260513.135.3`
- Passes locally on macOS

Same commit, same JDK (Temurin 21.0.11) in all three.

## Symptom

WireMock registers its dynamic port in the Spring `Environment` (visible as `Adding property 'foo.service.url=http://localhost:<random>'` before the Spring Boot banner), but `FooServiceProperties` ends up bound to the static fallback (`http://localhost:9999`). The test prints both values:

```
DEBUG bound url     = http://localhost:9999          // static fallback (broken on ubuntu-24.04)
DEBUG wiremock url  = http://localhost:<random>      // what should have been bound
```

## How to reproduce

The CI workflow runs the same test as a matrix on three runners:

| Runner          | Result |
|-----------------|--------|
| `ubuntu-latest` | FAIL   |
| `ubuntu-24.04`  | FAIL   |
| `ubuntu-22.04`  | PASS   |

Locally: `mvn verify` (passes).
