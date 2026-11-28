package com.raju.learning;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableScheduling;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;

@SpringBootApplication
@EnableScheduling
public class SpringSecurityMfaDemoApplication {

  @SuppressWarnings("resource")
  static void main(String[] args) {
    SpringApplication.run(SpringSecurityMfaDemoApplication.class, args);
  }

  @Controller
  static class AppController {

    @GetMapping("/profile")
    String profile() {
      return "profile";
    }

  }

}
