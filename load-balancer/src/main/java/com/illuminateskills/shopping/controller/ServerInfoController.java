package com.illuminateskills.shopping.controller;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api")
public class ServerInfoController {

    @Value("${app.server-name}")
    private String serverName;

    @Value("${server.port}")
    private int port;

    @GetMapping("/server-info")
    public ServerInfo serverInfo() {
        return new ServerInfo(serverName, port, "UP");
    }

    public record ServerInfo(String server, int port, String status) {}
}
