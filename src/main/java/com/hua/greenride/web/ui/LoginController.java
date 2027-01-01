package com.hua.greenride.web.ui;

//import java.util.regex.Matcher;
//import java.util.regex.Pattern;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
//import org.springframework.web.bind.annotation.ModelAttribute;
//import org.springframework.web.bind.annotation.PostMapping;

import com.hua.greenride.core.port.model.LoginRequest;
//import com.hua.greenride.core.port.model.LoginResult;
import com.hua.greenride.core.service.UserLoginService;

@Controller
public class LoginController {
    //private static final int EMAIL_MAX_LENGTH = 256;

    private final UserLoginService userLoginService;

    public LoginController(final UserLoginService userLoginService) {
        if (userLoginService == null) throw new NullPointerException();

        this.userLoginService = userLoginService;
    }

    @GetMapping("/login")
    public String showLoginForm(final Model model) {
        // TODO: If user is already authenticated, redirect to home

        final LoginRequest loginRequest = new LoginRequest("", "");
        model.addAttribute("loginRequest", loginRequest);
        return "login";
    }

    /*@PostMapping ("/login")
    public String handleFormSubmission(
        @ModelAttribute("loginRequest") final LoginRequest loginRequest,
        final Model model
    ) {
        final String email = loginRequest.email();
        final String rawPassword = loginRequest.rawPassword();

        if (email.length() > EMAIL_MAX_LENGTH) {
            model.addAttribute("errorMessage", "Max length for email is 256 characters");
            return "login";
        }

        if (email.isBlank()) {
            model.addAttribute("errorMessage", "Email cannot be blank");
            return "login";
        }

        Pattern p = Pattern.compile("^[a-zA-Z0-9._%+-]+@[a-zA-Z0-9.-]+\\.[a-zA-Z]{2,}$");
        Matcher m = p.matcher(email);
        if (!m.matches()) {
            model.addAttribute("errorMessage", "Invalid email address");
            return "login";
        }

        if (rawPassword.isBlank()) {
            model.addAttribute("errorMessage", "Password cannot be blank");
            return "login";
        }

        LoginResult loginResult = userLoginService.login(loginRequest);
        if (loginResult.loggedin()) {
            // TODO: Pass the loginResult's UserView instance to home as well

            return "redirect:/home";
        } else {
            model.addAttribute("errorMessage", loginResult.failureReason());
            return "login";
        }
    }*/
}
