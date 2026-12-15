package com.memory.site.controller;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
public class SpaController {
    @GetMapping({
            "/history",
            "/nanjing",
            "/victory",
            "/activities",
            "/activities/**",
            "/login",
            "/register",
            "/dashboard",
            "/dashboard/**"
    })
    public String forwardToApp() {
        return "forward:/index.html";
    }
}
