package com.restaurantiq.identity;

import org.springframework.boot.ApplicationRunner;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.bind.annotation.*;

@RestController @RequestMapping("/api/v1/auth")
@ConditionalOnProperty(name="app.public-demo", havingValue="true")
public class PublicDemoController {
 private final PublicDemoService demo;
 public PublicDemoController(PublicDemoService demo) { this.demo=demo; }
 @PostMapping("/demo") AuthDtos.LoginResponse session() { return demo.session(); }

 @Configuration @ConditionalOnProperty(name="app.public-demo", havingValue="true")
 static class SeedConfiguration {
  @Bean ApplicationRunner seedPublicDemo(PublicDemoService demo) { return args -> demo.seed(); }
 }
}
