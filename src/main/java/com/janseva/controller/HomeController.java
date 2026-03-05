
package com.janseva.controller;

import java.util.List;
import java.util.Map;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.ui.Model;
import jakarta.servlet.http.HttpSession;

@Controller
public class HomeController {

    @GetMapping("/")
    public String home(Model model, HttpSession session) {

        // Check logged in user
        Object user = session.getAttribute("user");

        // Default services (for all users)
        List<Map<String,String>> services = List.of(
                Map.of("name","Aadhar Update","description","Update your Aadhar details"),
                Map.of("name","PAN Card","description","Apply for new PAN card"),
                Map.of("name","Income Certificate","description","Apply for income certificate"),
                Map.of("name","Caste Certificate","description","Apply for caste certificate")
        );

        model.addAttribute("services", services);

        // If user NOT logged in
        if (user == null) {
            model.addAttribute("username", "Guest");
            model.addAttribute("totalRequests", 0);
            return "index";
        }

        // If user logged in
        model.addAttribute("username", user);
        model.addAttribute("totalRequests", 120);

        return "index";
    }

    @GetMapping("/login")
    public String loginPage() {
        return "login";
    }

    @PostMapping("/login")
    public String login(
            @RequestParam(name = "username", required = false) String username,
            @RequestParam(name = "password", required = false) String password,
            HttpSession session,
            Model model
    ) {

        String u = username == null ? "" : username.trim();
        String p = password == null ? "" : password;

        if (u.isBlank() || p.isBlank()) {
            model.addAttribute("error", "Username and password are required.");
            model.addAttribute("username", u);
            return "login";
        }

        // For demo purposes, accept any non-empty username/password.
        // In a real app, you would validate against a user database.
        session.setAttribute("user", u);

        return "redirect:/services";
    }

    @GetMapping("/logout")
    public String logout(HttpSession session){
        session.invalidate();
        return "redirect:/";
    }
}
