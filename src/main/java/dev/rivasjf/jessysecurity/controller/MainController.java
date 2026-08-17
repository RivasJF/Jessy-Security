package dev.rivasjf.jessysecurity.controller;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;
import java.time.Instant;

@RestController
public class MainController {

    @GetMapping("/")
    public String home() {
        return "Hello, World!";
    }

    @GetMapping("/now")
    public String now() {
        return Instant.now().toString();
    }
}
