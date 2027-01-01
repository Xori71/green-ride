package com.hua.greenride.web.ui;

import com.hua.greenride.core.port.model.UserView;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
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
    public String showHomePage(@AuthenticationPrincipal UserView userView, Model model){
        model.addAttribute("user", userView);
        return "home";
    }
}
