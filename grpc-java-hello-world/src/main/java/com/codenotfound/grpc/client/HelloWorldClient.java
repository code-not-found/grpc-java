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
