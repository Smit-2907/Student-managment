package com.sahaj.studentmanagement.studentmanagement.controller;

import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
public class RedirectController {

    @GetMapping("/dashboard-redirect")
    public String redirectBasedOnRole(Authentication authentication) {

        String role = authentication.getAuthorities().iterator().next().getAuthority();

        if (role.equals("ROLE_ADMIN")) {
            return "redirect:/admin/dashboard";

        } else if (role.equals("ROLE_FACULTY")) {
            return "redirect:/faculty/dashboard";

        } else if (role.equals("ROLE_STUDENT")) {
            return "redirect:/student/dashboard";
        }

        return "redirect:/login";
    }
}
