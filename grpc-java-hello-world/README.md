# gRPC Java Hello World Example

_This tutorial is also on [codenotfound.com](https://codenotfound.com/blog/grpc-java-hello-world/)._

This guide walks you through the process of creating a [gRPC](https://grpc.io/) service and a client that calls it, using [grpc-java](https://github.com/grpc/grpc-java), [Spring Boot](https://spring.io/projects/spring-boot) and [Maven](https://maven.apache.org/). It is the starting point for the other tutorials in this repository, so it is a good place to begin if you are new to gRPC.

## What You Will Build

You will build a Spring Boot application with a Hello World **gRPC server** that turns a person's first and last name into a greeting, and a **client** that calls it over the network. An automated test starts the server on a free port and checks the greeting the client gets back.

## What You Need

* About 14 minutes to read
* A favorite text editor or IDE
* A JDK, version 17 or later. The example uses Java 25.
* Nothing else: the Maven wrapper downloads Maven for you, and the build downloads the Protocol Buffers compiler, so you don't need to install Maven or `protoc`.

> [!TIP]
> If you want to learn more about gRPC, head over to the [gRPC Java tutorials page](../README.md).

## What is gRPC?

[gRPC](https://grpc.io/about/) is a high-performance, open source framework for remote procedure calls (RPC). A client calls a method on a server application on another machine as if it were a local method. gRPC was initially developed at Google and is now a [Cloud Native Computing Foundation](https://www.cncf.io/projects/grpc/) project.

You describe a service, its methods and their messages in a `.proto` file using [Protocol Buffers](https://protobuf.dev/), Google's language-neutral mechanism for serializing structured data. From that file, the Protocol Buffers compiler generates the message classes and the client and server code in [many languages](https://grpc.io/docs/languages/). The calls go over HTTP/2, and the messages travel in the compact binary Protocol Buffers format.

To show how gRPC works, let's build a client and a server for a simple Hello World service.

## General Project Overview

Tools used:

* gRPC Java 1.84 (managed by Spring Boot)
* Protocol Buffers 4.36 (managed by Spring Boot)
* Spring gRPC 1.1 (managed by Spring Boot)
* Spring Boot 4.2
* Java 25
* Maven 3.10 (provided by the Maven wrapper)

Our project has the following directory structure:

```text
grpc-java-hello-world
├── .mvn/wrapper/maven-wrapper.properties
├── mvnw
├── mvnw.cmd
├── pom.xml
└── src
    ├── main
    │   ├── java/com/codenotfound/grpc
    │   │   ├── SpringGrpcApplication.java
    │   │   ├── client
    │   │   │   └── HelloWorldClient.java
    │   │   └── server
    │   │       └── HelloWorldServiceImpl.java
    │   ├── proto
    │   │   └── HelloWorld.proto
    │   └── resources
    │       └── application.yml
    └── test
        └── java/com/codenotfound/grpc
            └── SpringGrpcApplicationTest.java
```

The diagram shows how a call travels from the test to the service and back:

```mermaid
flowchart TD
    test["SpringGrpcApplicationTest"] -->|"sayHello(John, Doe)"| client["HelloWorldClient"]
    client -->|Person| stub["HelloWorldServiceBlockingStub"]
    stub -->|"channel 'helloworld', HTTP/2"| server["gRPC server (Netty)"]
    server -->|Person| service["HelloWorldServiceImpl"]
    service -->|Greeting| server
    server -->|Greeting| stub
```

## Define the Service with Protocol Buffers

A gRPC service starts with its definition in a `.proto` file. We define two **messages**: a `Person` with a first and last name, and a `Greeting` with a message. The `HelloWorldService` has one `sayHello()` method that takes a `Person` from the client and returns a `Greeting` from the server.

Each field has a type, a name and a **field number**. The binary format uses the number, not the name, to identify a field, so don't change the number of a field once the service is in use.

At the top we say that the file uses version 3 of the Protocol Buffers language (`proto3`), and we set the package. The `java_multiple_files` option generates a separate Java file for each message and service, instead of nesting them all in one class. The [proto3 language guide](https://protobuf.dev/programming-guides/proto3/) explains all the options.

Create the file in `src/main/proto`, the folder where the Maven plugin looks for `.proto` files:

```proto
syntax = "proto3";

package com.codenotfound.grpc.helloworld;

// generate a separate Java file for each message and service
option java_multiple_files = true;

// the request: the person to greet
message Person {
  string first_name = 1;
  string last_name = 2;
}

// the response: the greeting for that person
message Greeting {
  string message = 1;
}

service HelloWorldService {
  // sends one Person and gets one Greeting back
  rpc sayHello (Person) returns (Greeting);
}
```

## Maven Setup

We build and run our example using **Maven**. You do not need to install it: the project contains the [Maven wrapper](https://maven.apache.org/tools/wrapper/) (`mvnw` and `mvnw.cmd`) that downloads the right Maven version for you. The only thing you need is a **JDK**. This example uses **Java 25**, the current long-term support (LTS) release. You can download a free, open source build from [Eclipse Temurin](https://adoptium.net/temurin/releases/?version=25).

> [!NOTE]
> Spring Boot 4 runs on Java 17 and higher. If you are not on Java 25 yet, change the `java.version` property in the `pom.xml` to the version you have installed (for example `17` or `21`). The example builds and its test passes on Java 17 as well.

Let's use [Spring Initializr](https://start.spring.io/) to generate our Maven project. The below link opens Spring Initializr with all the options of this example already filled in. The selected dependencies are **Spring gRPC Server** and **Spring gRPC Client**.

**[Open the pre-filled Spring Initializr form](https://start.spring.io/#!type=maven-project&language=java&platformVersion=4.2.0&packaging=jar&jvmVersion=25&groupId=com.codenotfound&artifactId=grpc-java-hello-world&name=grpc-java-hello-world&description=gRPC%20Java%20Hello%20World%20Example&packageName=com.codenotfound.grpc&dependencies=spring-grpc-server,spring-grpc-client)**

Click `Generate` to generate and download the Spring Boot project template. At the root of the project, you'll find a `pom.xml` file which is the XML representation of the Maven project.

To avoid having to manage the version compatibility of the different dependencies, we inherit the defaults from the `spring-boot-starter-parent` parent POM. Spring Boot 4.2 manages grpc-java, Protocol Buffers and [Spring gRPC](https://spring.io/projects/spring-grpc), the project that integrates gRPC with Spring, so none of them has a version in our `pom.xml`.

The generated project contains these [Spring Boot Starters](https://docs.spring.io/spring-boot/reference/using/build-systems.html#using.build-systems.starters):

* `spring-boot-starter-grpc-server` brings in grpc-java with a [Netty](https://netty.io/) based server and the Spring Boot auto-configuration that starts it.
* `spring-boot-starter-grpc-client` brings in the auto-configuration that creates client channels and stubs.
* `spring-boot-starter-grpc-server-test` and `spring-boot-starter-grpc-client-test` are test-scoped starters. They include the libraries to test Spring Boot applications ([JUnit](https://junit.org/), [AssertJ](https://assertj.github.io/doc/) and [Mockito](https://site.mockito.org/)) and the gRPC test support. We don't use the gRPC test support in this example, as our test talks to a real server over the network.

> [!NOTE]
> A real application usually is either a server or a client. This example is both, so the test can call the service without a second application.

In the plugins section, you'll find two plugins:

* The [protobuf-maven-plugin](https://ascopes.github.io/protobuf-maven-plugin/) by ascopes compiles the `.proto` files in `src/main/proto` into Java code. It downloads the right `protoc` compiler for your operating system from Maven Central, so it needs no other plugins or extensions.
* The [Spring Boot Maven Plugin](https://docs.spring.io/spring-boot/maven-plugin/) allows us to build a single, runnable "uber-jar". This is a convenient way to execute and transport code. Also, the plugin allows you to start the example via a Maven command.

```xml
<?xml version="1.0" encoding="UTF-8"?>
<project xmlns="http://maven.apache.org/POM/4.0.0" xmlns:xsi="http://www.w3.org/2001/XMLSchema-instance"
  xsi:schemaLocation="http://maven.apache.org/POM/4.0.0 https://maven.apache.org/xsd/maven-4.0.0.xsd">
  <modelVersion>4.0.0</modelVersion>

  <parent>
    <groupId>org.springframework.boot</groupId>
    <artifactId>spring-boot-starter-parent</artifactId>
    <version>4.2.0</version>
    <relativePath /> <!-- lookup parent from repository -->
  </parent>

  <groupId>com.codenotfound</groupId>
  <artifactId>grpc-java-hello-world</artifactId>
  <version>0.0.1-SNAPSHOT</version>

  <name>grpc-java-hello-world</name>
  <description>gRPC Java Hello World Example</description>
  <url>https://github.com/code-not-found/grpc-java/tree/master/grpc-java-hello-world</url>

  <properties>
    <java.version>25</java.version>
  </properties>

  <dependencies>
    <dependency>
      <groupId>org.springframework.boot</groupId>
      <artifactId>spring-boot-starter-grpc-server</artifactId>
    </dependency>
    <dependency>
      <groupId>org.springframework.boot</groupId>
      <artifactId>spring-boot-starter-grpc-client</artifactId>
    </dependency>

    <dependency>
      <groupId>org.springframework.boot</groupId>
      <artifactId>spring-boot-starter-grpc-server-test</artifactId>
      <scope>test</scope>
    </dependency>
    <dependency>
      <groupId>org.springframework.boot</groupId>
      <artifactId>spring-boot-starter-grpc-client-test</artifactId>
      <scope>test</scope>
    </dependency>
  </dependencies>

  <build>
    <plugins>
      <plugin>
        <groupId>io.github.ascopes</groupId>
        <artifactId>protobuf-maven-plugin</artifactId>
      </plugin>
      <plugin>
        <groupId>org.springframework.boot</groupId>
        <artifactId>spring-boot-maven-plugin</artifactId>
      </plugin>
    </plugins>
  </build>

  <profiles>
    <profile>
      <!-- hides JVM warnings in the test output that are not caused by our code: the Mockito agent
        being loaded dynamically and the class data sharing warning it causes -->
      <id>quiet-tests</id>
      <activation>
        <jdk>[24,)</jdk>
      </activation>
      <properties>
        <argLine>-Xshare:off -XX:+EnableDynamicAgentLoading</argLine>
      </properties>
    </profile>
  </profiles>

</project>
```

The `protobuf-maven-plugin` has no version or configuration in our `pom.xml`: the `spring-boot-starter-parent` configures it for us. It uses the `protoc` version that matches the `protobuf-java` library, adds the `protoc-gen-grpc-java` plugin that generates the gRPC service classes, and runs the `generate` goal during the build. This is the configuration it inherits:

<!-- readme-check: skip -->
```xml
<plugin>
  <groupId>io.github.ascopes</groupId>
  <artifactId>protobuf-maven-plugin</artifactId>
  <configuration>
    <protoc>${protobuf-java.version}</protoc>
    <plugins>
      <plugin kind="binary-maven">
        <groupId>io.grpc</groupId>
        <artifactId>protoc-gen-grpc-java</artifactId>
        <version>${grpc-java.version}</version>
        <options>@generated=omit</options>
      </plugin>
    </plugins>
  </configuration>
  <executions>
    <execution>
      <id>generate</id>
      <goals>
        <goal>generate</goal>
      </goals>
    </execution>
  </executions>
</plugin>
```

The `quiet-tests` profile at the bottom of our `pom.xml` is not needed for gRPC. On Java 24 and newer it passes two JVM options to the tests, which hide the warnings Mockito causes when it attaches its agent at runtime. The profile only activates on Java 24 and newer. All examples in this repository contain it.

Run the following command (on Windows, use `mvnw` instead of `./mvnw`) to generate the code:

```bash
./mvnw compile
```

The plugin generates these classes in `target/generated-sources/protobuf`, and Maven compiles them together with our own code:

* `Person` and `Greeting`: the message classes, with a builder to create them. `PersonOrBuilder` and `GreetingOrBuilder` are the interfaces they share with their builders.
* `HelloWorld`: the descriptor of the `.proto` file.
* `HelloWorldServiceGrpc`: the gRPC code. It contains `HelloWorldServiceImplBase`, the base class for the server, and four client stubs: an asynchronous `HelloWorldServiceStub`, a `HelloWorldServiceBlockingStub`, a `HelloWorldServiceBlockingV2Stub` and a `HelloWorldServiceFutureStub`.

## Spring Boot Setup

Create a `SpringGrpcApplication` class with a `main()` method that uses Spring Boot's `SpringApplication.run()` to launch the application.

> [!NOTE]
> `@SpringBootApplication` is a convenience annotation that adds `@Configuration`, `@EnableAutoConfiguration`, and `@ComponentScan`.

The [`@ImportGrpcClients`](https://docs.spring.io/spring-boot/reference/io/grpc.html#io.grpc.client) annotation tells Spring gRPC to create a bean for the `HelloWorldServiceBlockingStub`, so our client can have it injected. The `target` is the name of a **channel**, the connection to a gRPC server. We call it `helloworld` and set its address in `application.yml`. That way the address of the server is configuration instead of code.

```java
package com.codenotfound.grpc;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.grpc.client.ImportGrpcClients;

import com.codenotfound.grpc.helloworld.HelloWorldServiceGrpc;

@SpringBootApplication
@ImportGrpcClients(target = "helloworld",
    types = HelloWorldServiceGrpc.HelloWorldServiceBlockingStub.class)
public class SpringGrpcApplication {

  public static void main(String[] args) {
    SpringApplication.run(SpringGrpcApplication.class, args);
  }
}
```

Spring Boot **auto-configures gRPC** for us, so we don't write any code to start a server or to open a channel. The table shows which beans Spring Boot creates, what uses them and what configures them:

| Bean created by Spring Boot | Used by | Configured by |
| --- | --- | --- |
| `NettyGrpcServerFactory` | the gRPC server, which serves every `BindableService` bean, like our `HelloWorldServiceImpl` | `spring.grpc.server.*` |
| `GrpcChannelFactory` | the stub beans, to open a channel to the server | `spring.grpc.client.channel.<name>.*` |
| `HelloWorldServiceBlockingStub` | our `HelloWorldClient`, to call the service | the `@ImportGrpcClients` annotation |
| the reflection and health services | gRPC tools such as [grpcurl](https://github.com/fullstorydev/grpcurl), and load balancers that check whether the server is up | `spring.grpc.server.reflection.*` and `spring.grpc.server.health.*` |

Create an `application.yml` [YAML](https://yaml.org/) properties file under `src/main/resources`. The properties under `spring.grpc` are [picked up by Spring Boot](https://docs.spring.io/spring-boot/reference/io/grpc.html) to configure these beans.

```yaml
spring:
  grpc:
    server:
      # the port on which the gRPC server listens
      port: 9090
    client:
      channel:
        # the channel named in @ImportGrpcClients(target = "helloworld")
        helloworld:
          # the address of the gRPC server: our own server, on the port above
          target: static://localhost:${spring.grpc.server.port}

logging:
  level:
    root: WARN
    com.codenotfound: INFO
    # shows which gRPC services are registered and on which port the server listens
    org.springframework.grpc.server: INFO
```

This is what each property does, and which bean it ends up in:

* `server.port` is the port the Netty server listens on. 9090 is also the default, but we need the property for the channel below, and the test replaces it with a free port.
* `client.channel.helloworld.target` is the address of the server for the `helloworld` channel. `static://` means a fixed host and port. The `${spring.grpc.server.port}` placeholder makes the channel follow the server port, so the test only has to change one property. Spring Boot opens the channel in plaintext: we don't set `ssl.enabled`, and the server has no certificate. When we turn on `ssl.enabled` for the channel, the call fails with `UNAVAILABLE` because the server doesn't speak TLS.
* The `logging` levels keep the output short. The `org.springframework.grpc.server` level shows the services the server registers and the port it listens on.

For a complete list of the available properties, consult the [Spring Boot reference documentation](https://docs.spring.io/spring-boot/appendix/application-properties/index.html) (look for the `spring.grpc.*` entries).

## Create the Server

The service implementation is the `HelloWorldServiceImpl` class. It extends `HelloWorldServiceImplBase`, the base class that was generated from the `HelloWorld.proto` file, and overrides its `sayHello()` method. The method creates a `Greeting` from the first and last name of the `Person` in the request.

The method doesn't return the `Greeting`. Instead, it passes it to a `StreamObserver`: `onNext()` sends a response and `onCompleted()` tells gRPC that the call is finished. That is how a server sends responses in gRPC, and it is the same for a method that streams many responses. Whether the client waits for the response or not is up to the client, as we'll see below.

The [`@GrpcService`](https://docs.spring.io/spring-grpc/reference/server.html#_create_a_grpc_service) annotation makes the class a Spring bean. Spring Boot registers every bean that implements `BindableService`, which all generated base classes do, with the gRPC server.

```java
package com.codenotfound.grpc.server;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.grpc.server.service.GrpcService;

import com.codenotfound.grpc.helloworld.Greeting;
import com.codenotfound.grpc.helloworld.HelloWorldServiceGrpc;
import com.codenotfound.grpc.helloworld.Person;

import io.grpc.stub.StreamObserver;

@GrpcService
public class HelloWorldServiceImpl extends HelloWorldServiceGrpc.HelloWorldServiceImplBase {

  private static final Logger LOGGER = LoggerFactory.getLogger(HelloWorldServiceImpl.class);

  @Override
  public void sayHello(Person request, StreamObserver<Greeting> responseObserver) {
    LOGGER.info("server received {}", request);

    String message = "Hello " + request.getFirstName() + " " + request.getLastName() + "!";
    Greeting greeting = Greeting.newBuilder().setMessage(message).build();
    LOGGER.info("server responded {}", greeting);

    responseObserver.onNext(greeting);
    responseObserver.onCompleted();
  }
}
```

## Create the Client

A client calls a gRPC service through a **stub**. The generated code contains a few kinds of stubs. The **blocking stub** waits for the response, the **asynchronous stub** returns at once and passes the response to a `StreamObserver` later. For a Hello World example the blocking stub is the simplest.

The `HelloWorldClient` gets the `HelloWorldServiceBlockingStub` bean injected through its constructor. Spring gRPC created that bean for the `helloworld` channel, so the client doesn't build a channel itself and doesn't know where the server is. The `sayHello()` method builds a `Person` with the generated builder, calls the service and returns the message of the `Greeting`.

```java
package com.codenotfound.grpc.client;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

import com.codenotfound.grpc.helloworld.Greeting;
import com.codenotfound.grpc.helloworld.HelloWorldServiceGrpc;
import com.codenotfound.grpc.helloworld.Person;

@Component
public class HelloWorldClient {

  private static final Logger LOGGER = LoggerFactory.getLogger(HelloWorldClient.class);

  private final HelloWorldServiceGrpc.HelloWorldServiceBlockingStub stub;

  public HelloWorldClient(HelloWorldServiceGrpc.HelloWorldServiceBlockingStub stub) {
    this.stub = stub;
  }

  public String sayHello(String firstName, String lastName) {
    Person person = Person.newBuilder().setFirstName(firstName).setLastName(lastName).build();
    LOGGER.info("client sending {}", person);

    Greeting greeting = stub.sayHello(person);
    LOGGER.info("client received {}", greeting);

    return greeting.getMessage();
  }
}
```

## Test the Client and the Server

The `SpringGrpcApplicationTest` uses the `HelloWorldClient` to call the service and checks the greeting it gets back. `@SpringBootTest` starts the whole application, including the gRPC server.

The server listens on a real network port, so the test goes over HTTP/2 just like a client in another application would. To avoid a clash with anything else running on port 9090, the test asks `TestSocketUtils` for a free port and registers it as `spring.grpc.server.port` with `@DynamicPropertySource`. Thanks to the placeholder in `application.yml`, the `helloworld` channel connects to that same port.

```java
package com.codenotfound.grpc;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.springframework.test.util.TestSocketUtils;

import com.codenotfound.grpc.client.HelloWorldClient;

@SpringBootTest
class SpringGrpcApplicationTest {

  private static final int PORT = TestSocketUtils.findAvailableTcpPort();

  @DynamicPropertySource
  static void grpcServerPort(DynamicPropertyRegistry registry) {
    registry.add("spring.grpc.server.port", () -> PORT);
  }

  @Autowired
  private HelloWorldClient helloWorldClient;

  @Test
  void testSayHello() {
    assertThat(helloWorldClient.sayHello("John", "Doe")).isEqualTo("Hello John Doe!");
  }
}
```

> [!TIP]
> Spring Boot can also replace the network with an in-process transport in tests, using `@AutoConfigureTestGrpcTransport`. That is faster, but it skips the network. The [Spring Boot reference documentation](https://docs.spring.io/spring-boot/reference/io/grpc.html#io.grpc.testing) shows both ways.

In order to run the above test case, open a command prompt in the project root folder and execute the following command:

```bash
./mvnw test
```

The result is a successful build. The server registers our service next to the reflection and health services, listens on the free port, and the client gets its greeting:

```text
 :: Spring Boot ::                (v4.2.0)

2026-12-15T14:23:54.582+01:00  INFO 20272 --- [           main] c.c.grpc.SpringGrpcApplicationTest       : Starting SpringGrpcApplicationTest using Java 25.0.5.1 with PID 20272 (started by CodeNotFound in D:\repos\grpc-java\grpc-java-hello-world)
2026-12-15T14:23:54.583+01:00  INFO 20272 --- [           main] c.c.grpc.SpringGrpcApplicationTest       : No active profile set, falling back to 1 default profile: "default"
2026-12-15T14:23:55.247+01:00  INFO 20272 --- [           main] o.s.grpc.server.NettyGrpcServerFactory   : Registered gRPC service: com.codenotfound.grpc.helloworld.HelloWorldService
2026-12-15T14:23:55.248+01:00  INFO 20272 --- [           main] o.s.grpc.server.NettyGrpcServerFactory   : Registered gRPC service: grpc.reflection.v1.ServerReflection
2026-12-15T14:23:55.249+01:00  INFO 20272 --- [           main] o.s.grpc.server.NettyGrpcServerFactory   : Registered gRPC service: grpc.health.v1.Health
2026-12-15T14:23:55.310+01:00  INFO 20272 --- [           main] o.s.g.s.lifecycle.GrpcServerLifecycle    : gRPC Server started, listening on address: [/[0:0:0:0:0:0:0:0]:23272], port: 23272
2026-12-15T14:23:55.313+01:00  INFO 20272 --- [           main] c.c.grpc.SpringGrpcApplicationTest       : Started SpringGrpcApplicationTest in 0.93 seconds (process running for 1.758)
2026-12-15T14:23:55.688+01:00  INFO 20272 --- [           main] c.c.grpc.client.HelloWorldClient         : client sending first_name: "John"
last_name: "Doe"

2026-12-15T14:23:55.893+01:00  INFO 20272 --- [ault-executor-0] c.c.grpc.server.HelloWorldServiceImpl    : server received first_name: "John"
last_name: "Doe"

2026-12-15T14:23:55.894+01:00  INFO 20272 --- [ault-executor-0] c.c.grpc.server.HelloWorldServiceImpl    : server responded message: "Hello John Doe!"

2026-12-15T14:23:55.900+01:00  INFO 20272 --- [           main] c.c.grpc.client.HelloWorldClient         : client received message: "Hello John Doe!"

[INFO] Tests run: 1, Failures: 0, Errors: 0, Skipped: 0, Time elapsed: 1.887 s -- in com.codenotfound.grpc.SpringGrpcApplicationTest
[INFO]
[INFO] Results:
[INFO]
[INFO] Tests run: 1, Failures: 0, Errors: 0, Skipped: 0
[INFO]
[INFO] ------------------------------------------------------------------------
[INFO] BUILD SUCCESS
[INFO] ------------------------------------------------------------------------
```

The messages are logged in the Protocol Buffers text format, which puts each field on its own line. Note that the server handles the call on a gRPC thread, `grpc-default-executor-0` (the log shows only its last 15 characters), not on the `main` thread of the test.

You can also start the application on its own with `./mvnw spring-boot:run`. The server then listens on port 9090 until you stop it with `Ctrl+C`. Nothing calls it in that case: the client is only used by the test.

In this getting started tutorial you learned how to define a gRPC service with Protocol Buffers, generate the Java code with Maven, implement the service, call it with a blocking stub, and test both over a real network connection.

If you found this sample useful or have a question you would like to ask, [open an issue or start a discussion on GitHub](https://github.com/code-not-found/grpc-java/issues).
