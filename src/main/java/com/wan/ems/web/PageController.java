package com.wan.ems.web;

import jakarta.servlet.http.HttpSession;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
public class PageController {
    @GetMapping("/login")
    public String login(HttpSession session) {
        return session.getAttribute(AuthInterceptor.SESSION_USER) == null ? "login" : "redirect:/";
    }

    @GetMapping("/")
    public String dashboard(HttpSession session, Model model) {
        LoggedInUser user = (LoggedInUser) session.getAttribute(AuthInterceptor.SESSION_USER);
        if (user == null) {
            return "redirect:/login";
        }
        model.addAttribute("user", user);
        return "dashboard";
    }
}
