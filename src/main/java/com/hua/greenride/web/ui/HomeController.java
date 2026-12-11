package com.hua.greenride.web.ui;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
public class HomeController {

	@GetMapping({"/", "/index"})
    public String root() {
        // Landing page with the Log in and Sign up buttons
        return "index";
    }

    @GetMapping("/home")
    public String home(Model model) {
        // Temporary value: no logged-in user exists yet
        model.addAttribute("firstName", "Guest");
        return "home";
    }
}