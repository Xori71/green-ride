package com.hua.greenride.web.ui;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;

import com.google.i18n.phonenumbers.PhoneNumberUtil;

import java.util.regex.Matcher;
import java.util.regex.Pattern;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;

import com.hua.greenride.core.port.model.RegistrationRequest;
import com.hua.greenride.core.port.model.RegistrationResult;
import com.hua.greenride.core.service.PhoneNumberValidator;
import com.hua.greenride.core.service.UserRegistrationService;

@Controller
public class RegistrationController {
    private final UserRegistrationService registrationService;
    private final static int NAME_CHARACTER_LIMIT = 32;
    private final static int EMAIL_CHARACTER_LIMIT = 256;
    private final static int PHONE_NUMBER_MAX_DIGITS = 18;
    
 // One entry of the phone prefix dropdown, for example GR / Greece / 30
    public record CountryOption(String isoCode, String name, int dialCode) {}

    private static final List<CountryOption> COUNTRIES = buildCountries();

    // Built once when the class loads, using the same library as the phone validator
    private static List<CountryOption> buildCountries() {
        PhoneNumberUtil util = PhoneNumberUtil.getInstance();
        return util.getSupportedRegions().stream()
            .map(region -> new CountryOption(
                region,
                Locale.of("", region).getDisplayCountry(Locale.ENGLISH),
                util.getCountryCodeForRegion(region)))
            // Java returns the bare code when it has no name for a region, so hide those
            .filter(country -> !country.name().equals(country.isoCode()))
            .sorted(Comparator.comparing(CountryOption::name))
            .toList();
    }

    /* Runs before every handler in this controller, so the list is also there
       when the form is shown again after a validation error */
    @ModelAttribute("countries")
    public List<CountryOption> countries() {
        return COUNTRIES;
    }
    
    
    public RegistrationController(
        final UserRegistrationService registrationService,
        final PhoneNumberValidator phoneNumberValidator
    ) {
        if (registrationService == null) throw new NullPointerException();

        this.registrationService = registrationService;
    }

    @GetMapping("/register")
    public String showRegistrationForm(final Model model) {
        // TODO if user is authenticated, redirect to tickets

        final RegistrationRequest registrationRequest = new RegistrationRequest("", "", "", "", "");
        model.addAttribute("registrationRequest", registrationRequest);
        return "register";
    }

    @PostMapping("/register")
    public String handleFormSubmission(
        @ModelAttribute("registrationRequest") final RegistrationRequest registrationRequest,
        final Model model
    ) {
        // TODO if user is authenticated, redirect to tickets

        String firstName = registrationRequest.firstName();
        String lastName = registrationRequest.lastName();
        String email = registrationRequest.email();
        String password = registrationRequest.rawPassword();
        String phoneNumber = registrationRequest.phoneNumber();

        if (firstName.length() > NAME_CHARACTER_LIMIT || lastName.length() > NAME_CHARACTER_LIMIT) {
            model.addAttribute("errorMessage", "Max length for fist and last name is 32 characters");
            return "register";
        }

        if (firstName.isBlank() || lastName.isBlank()) {
            model.addAttribute("errorMessage", "First and last name cannot be blank");
            return "register";
        }

        if (email.length() > EMAIL_CHARACTER_LIMIT) {
            model.addAttribute("errorMessage", "Max length for email is 256 characters");
            return "register";
        }

        if (email.isBlank()) {
            model.addAttribute("errorMessage", "Email cannot be blank");
            return "register";
        }

        Pattern p = Pattern.compile("^[a-zA-Z0-9._%+-]+@[a-zA-Z0-9.-]+\\.[a-zA-Z]{2,}$");
        Matcher m = p.matcher(email);
        if (!m.matches()) {
            model.addAttribute("errorMessage", "Invalid email address");
            return "register";
        }

        if (password.isBlank()) {
            model.addAttribute("errorMessage", "Password cannot be blank");
            return "register";
        }

        if (phoneNumber.length() > PHONE_NUMBER_MAX_DIGITS) {
            model.addAttribute("errorMessage", "Max length for phone number length is 18");
            return "register";
        }

        if (phoneNumber.isBlank()) {
            model.addAttribute("errorMessage", "Phone number cannot be blank");
            return "register";
        }

        RegistrationResult registrationResult = registrationService.register(registrationRequest);
        if (registrationResult.created()) {
            return "redirect:/login";
        } else {
            model.addAttribute("errorMessage", registrationResult.failureReason());
            return "register";
        }
    }
}
