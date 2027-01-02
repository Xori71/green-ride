package com.hua.greenride.web.ui;

import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ModelAttribute;

import com.hua.greenride.core.port.model.UserView;
import com.hua.greenride.core.service.model.AdminView;
import com.hua.greenride.core.service.model.DriverView;
import com.hua.greenride.core.service.model.PassengerView;

@ControllerAdvice
public class CurrentUserAdvice {

    // Runs before every controller method, so every page can show the navbar
    @ModelAttribute
    public void addCurrentUser(@AuthenticationPrincipal UserView userView, Model model) {
        if (userView == null) return;

        model.addAttribute("currentRole", userView.role().name());
        model.addAttribute("currentUserName", firstNameOf(userView));
    }

    private String firstNameOf(UserView userView) {
        return switch (userView) {
            case PassengerView passenger -> passenger.firstName();
            case DriverView driver -> driver.firstName();
            case AdminView admin -> admin.firstName();
            default -> "";
        };
    }
}