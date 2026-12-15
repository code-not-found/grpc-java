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
