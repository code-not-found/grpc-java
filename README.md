# gRPC Java Tutorials

[![Build](https://github.com/code-not-found/grpc-java/actions/workflows/build.yml/badge.svg)](https://github.com/code-not-found/grpc-java/actions/workflows/build.yml)
[![CodeQL](https://github.com/code-not-found/grpc-java/actions/workflows/codeql.yml/badge.svg)](https://github.com/code-not-found/grpc-java/actions/workflows/codeql.yml)
[![Quality Gate Status](https://sonarcloud.io/api/project_badges/measure?project=code-not-found_grpc-java&metric=alert_status)](https://sonarcloud.io/summary/new_code?id=code-not-found_grpc-java)
[![Coverage](https://sonarcloud.io/api/project_badges/measure?project=code-not-found_grpc-java&metric=coverage)](https://sonarcloud.io/summary/new_code?id=code-not-found_grpc-java)
[![MIT licensed](https://img.shields.io/badge/license-MIT-blue.svg)](./LICENSE)

Hands-on tutorials that get you up and running with [gRPC](https://grpc.io/) in Java, using [grpc-java](https://github.com/grpc/grpc-java) and the gRPC support of [Spring Boot](https://spring.io/projects/spring-boot).

Every tutorial is a **self-contained Maven project** with detailed explanations, working source code and a test that proves it works. The explanation lives in the `README.md` of each folder, right next to the code it describes. Everything is built and tested on every change with **Spring Boot 4.2** and **Java 25**.

## What is gRPC?

gRPC is a high-performance, open source framework for remote procedure calls. You describe a service and its messages in a `.proto` file with [Protocol Buffers](https://protobuf.dev/), generate the client and server code from it, and call the service over HTTP/2 as if it were a local method.

Spring Boot 4.2 includes gRPC support, based on [Spring gRPC](https://spring.io/projects/spring-grpc): it starts the gRPC server, registers your services, and creates client channels and stubs from a few properties.

## Tutorials

The tutorials are ordered as a learning path. If you are new to gRPC, start at the top.

_Would you like to see another tutorial? [Open an issue](https://github.com/code-not-found/grpc-java/issues)._

### Basics

| Tutorial | What you will learn | Status |
| --- | --- | --- |
| [gRPC Java Hello World Example](grpc-java-hello-world/README.md) | Define a service with Protocol Buffers, generate the code with Maven, implement the server and call it with a blocking stub | Up to date |
| gRPC Java Streaming Example | Server streaming, client streaming and bidirectional streaming | Planned ([#1](https://github.com/code-not-found/grpc-java/issues/1)) |

### Robust services

| Tutorial | What you will learn | Status |
| --- | --- | --- |
| gRPC Java Error Handling Example | Report errors with status codes and handle them in the client | Planned ([#2](https://github.com/code-not-found/grpc-java/issues/2)) |
| gRPC Java Interceptors Example | Add cross-cutting logic to every call, and send metadata (headers) with a call | Planned ([#3](https://github.com/code-not-found/grpc-java/issues/3)) |
| gRPC Java Deadlines Example | Make sure a client doesn't wait forever, and stop work the client has given up on | Planned ([#4](https://github.com/code-not-found/grpc-java/issues/4)) |

## Requirements

* A JDK. The tutorials use **Java 25**, a free open source build is available from [Eclipse Temurin](https://adoptium.net/temurin/releases/?version=25). Spring Boot 4 runs on Java 17 and higher, so an older JDK works if you change the `java.version` property in the `pom.xml`.
* Nothing else: every project contains the [Maven wrapper](https://maven.apache.org/tools/wrapper/), so you build it with `./mvnw verify` (`mvnw verify` on Windows). Run `./mvnw verify` in the repository root to build all tutorials at once. The build downloads the Protocol Buffers compiler (`protoc`) for your operating system, so you don't need to install it.

## Looking for the old version?

This repository used to contain a single example for Spring Boot 2.1 with a third-party gRPC starter. That code is still available under the [`legacy` tag](https://github.com/code-not-found/grpc-java/tree/legacy).

## References

* [gRPC - Documentation](https://grpc.io/docs/)
* [gRPC - Java Basics Tutorial](https://grpc.io/docs/languages/java/basics/)
* [Protocol Buffers - Language Guide (proto 3)](https://protobuf.dev/programming-guides/proto3/)
* [Spring Boot - gRPC Reference Documentation](https://docs.spring.io/spring-boot/reference/io/grpc.html)
* [Spring gRPC - Reference Documentation](https://docs.spring.io/spring-grpc/reference/)
* [GitHub - grpc/grpc-java](https://github.com/grpc/grpc-java)
* [Stack Overflow - grpc-java Questions](https://stackoverflow.com/questions/tagged/grpc-java)
