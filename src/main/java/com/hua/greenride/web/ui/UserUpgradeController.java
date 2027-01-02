package com.hua.greenride.web.ui;

import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;

import com.hua.greenride.core.port.model.UserUpgradeRequest;
import com.hua.greenride.core.port.model.UserUpgradeResult;
import com.hua.greenride.core.port.model.UserView;
import com.hua.greenride.core.service.UserUpgradeService;
import com.hua.greenride.core.service.UserViewService;

@Controller
public class UserUpgradeController {
    private final UserUpgradeService userUpgradeService;
    private final UserViewService userViewService;

    public UserUpgradeController(
        final UserUpgradeService userUpgradeService,
        final UserViewService userViewService
    ) {
        if (userUpgradeService == null) throw new NullPointerException();
        if (userViewService == null) throw new NullPointerException(); 

        this.userUpgradeService = userUpgradeService;
        this.userViewService = userViewService;
    }

    @GetMapping("/user-upgrade")
    public String showUpgradeForm(final Model model) {
        final UserUpgradeRequest userUpgradeRequest = new UserUpgradeRequest("", "");
        model.addAttribute("userUpgradeRequest", userUpgradeRequest);
        return "user-upgrade";
    }

    @PostMapping("/user-upgrade")
    public String handleUserUpgrade(
        @ModelAttribute("userUpgradeRequest") final UserUpgradeRequest upgradeRequest,
        final Model model,
        final Authentication authentication
    ) {
        final String licenseNumber = upgradeRequest.licenseNumber().toLowerCase();
        final String licensePlate = upgradeRequest.licencePlate().toLowerCase();
        final String userIdentifier = authentication.getName();
        final UserView userView = userViewService.getUserView(userIdentifier);
        final long userId = userView.id();
        final UserUpgradeResult result = userUpgradeService.upgrade(licenseNumber, licensePlate, userId);

        if (!result.success()) {
            model.addAttribute("errorMessage", "Could not proceed with the upgrade. Perhaps check your credentials?");
            return "user-upgrade";
        }

        return "home";
    }
}
