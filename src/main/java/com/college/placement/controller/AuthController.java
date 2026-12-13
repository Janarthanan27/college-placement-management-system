package com.college.placement.controller;

import com.college.placement.dto.RegisterRequest;
import com.college.placement.exception.BusinessRuleException;
import com.college.placement.security.CustomUserDetails;
import com.college.placement.service.UserService;
import jakarta.validation.Valid;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.List;

@Controller
public class AuthController {

    public static final List<String> DEPARTMENTS = List.of(
            "Computer Science",
            "Information Technology",
            "Electronics and Communication",
            "Electrical and Electronics",
            "Mechanical Engineering",
            "Civil Engineering",
            "Artificial Intelligence and Data Science"
    );

    private final UserService userService;

    public AuthController(UserService userService) {
        this.userService = userService;
    }

    @GetMapping("/")
    public String home(@AuthenticationPrincipal CustomUserDetails userDetails) {
        if (userDetails != null) {
            return switch (userDetails.getRole()) {
                case ADMIN -> "redirect:/admin/dashboard";
                case PLACEMENT_OFFICER -> "redirect:/officer/dashboard";
                case STUDENT -> "redirect:/student/dashboard";
            };
        }
        return "redirect:/login";
    }

    @GetMapping("/login")
    public String loginPage(@AuthenticationPrincipal CustomUserDetails userDetails) {
        if (userDetails != null) {
            return home(userDetails);
        }
        return "auth/login";
    }

    @GetMapping("/register")
    public String registerPage(Model model) {
        if (!model.containsAttribute("registerRequest")) {
            model.addAttribute("registerRequest", new RegisterRequest());
        }
        model.addAttribute("departments", DEPARTMENTS);
        return "auth/register";
    }

    @PostMapping("/register")
    public String registerStudent(@Valid @ModelAttribute("registerRequest") RegisterRequest request,
                                  BindingResult bindingResult,
                                  Model model,
                                  RedirectAttributes redirectAttributes) {
        if (bindingResult.hasErrors()) {
            model.addAttribute("departments", DEPARTMENTS);
            return "auth/register";
        }
        try {
            userService.registerStudent(request);
            redirectAttributes.addFlashAttribute("successMessage",
                    "Registration successful! Please sign in with your email and password.");
            return "redirect:/login";
        } catch (BusinessRuleException ex) {
            model.addAttribute("errorMessage", ex.getMessage());
            model.addAttribute("departments", DEPARTMENTS);
            return "auth/register";
        }
    }

    @GetMapping("/access-denied")
    public String accessDenied() {
        return "auth/access-denied";
    }
}
