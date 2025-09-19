package vn.iotstar.controller;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
public class HomeController {

    // mapping cho "/"
    @GetMapping("/")
    public String home() {
        // chỉ định file src/main/resources/templates/layout/main.html
        return "layout/main";
    }
}
