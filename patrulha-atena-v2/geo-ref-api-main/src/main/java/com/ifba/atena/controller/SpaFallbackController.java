package com.ifba.atena.controller;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
public class SpaFallbackController {

    @GetMapping(value = {"/policia", "/mulher", "/login"})
    public String forwardSpaRoutes() {
        return "forward:/index.html";
    }
}
