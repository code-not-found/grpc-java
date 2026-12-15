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
