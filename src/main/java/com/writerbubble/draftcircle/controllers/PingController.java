package com.writerbubble.draftcircle.controllers;

import com.writerbubble.draftcircle.apidata.Ping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api")
public class PingController {
    private static final String messageTemplate = "From API: %s";

    @GetMapping("/ping")
    public Ping ping(@RequestParam(value = "code", defaultValue = "1") int code, @RequestParam(value = "pingMessage", defaultValue = "OK") String message) {
        return new Ping(code, message);
    }
}
