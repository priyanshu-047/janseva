package com.janseva.controller;

import com.janseva.model.ServiceModel;
import com.janseva.model.Application;
import com.janseva.repository.ServiceRepository;
import com.janseva.repository.ApplicationRepository;

import jakarta.servlet.http.HttpSession;
import jakarta.validation.Valid;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.Optional;

@Controller
@RequestMapping("/admin")
public class AdminController {

    private static final String ADMIN_SESSION_KEY = "admin";

    private final ServiceRepository serviceRepository;
    private final ApplicationRepository applicationRepository;

    private final String adminUsername;
    private final String adminPassword;

    public AdminController(
            ServiceRepository serviceRepository,
            ApplicationRepository applicationRepository,
            @Value("${admin.username:admin}") String adminUsername,
            @Value("${admin.password:admin123}") String adminPassword
    ) {
        this.serviceRepository = serviceRepository;
        this.applicationRepository = applicationRepository;
        this.adminUsername = adminUsername;
        this.adminPassword = adminPassword;
    }

    private boolean isAdminLoggedIn(HttpSession session) {
        return session.getAttribute(ADMIN_SESSION_KEY) != null;
    }

    private String redirectToLoginWithNext(String next) {
        if (next == null || next.isBlank()) {
            return "redirect:/admin/login";
        }
        return "redirect:/admin/login?next=" + next;
    }

    @GetMapping({"", "/"})
    public String adminRoot(HttpSession session) {
        if (isAdminLoggedIn(session)) {
            return "redirect:/admin/dashboard";
        }
        return "redirect:/admin/login";
    }

    @GetMapping("/login")
    public String loginPage(
            @RequestParam(name = "next", required = false) String next,
            Model model,
            HttpSession session
    ) {
        if (isAdminLoggedIn(session)) {
            return "redirect:/admin/dashboard";
        }
        model.addAttribute("next", next);
        return "admin-login";
    }

    @PostMapping("/login")
    public String login(
            @RequestParam(name = "username", required = false) String username,
            @RequestParam(name = "password", required = false) String password,
            @RequestParam(name = "next", required = false) String next,
            HttpSession session,
            RedirectAttributes redirectAttributes
    ) {
        String u = username == null ? "" : username.trim();
        String p = password == null ? "" : password;

        if (u.isBlank() || p.isBlank()) {
            redirectAttributes.addFlashAttribute("error", "Username and password are required.");
            redirectAttributes.addFlashAttribute("username", u);
            return "redirect:/admin/login";
        }

        if (u.equals(adminUsername) && p.equals(adminPassword)) {
            session.setAttribute(ADMIN_SESSION_KEY, u);

            if (next != null && !next.isBlank() && next.startsWith("/")) {
                return "redirect:" + next;
            }

            return "redirect:/admin/dashboard";
        }

        redirectAttributes.addFlashAttribute("error", "Invalid username or password.");
        redirectAttributes.addFlashAttribute("username", u);
        return "redirect:/admin/login";
    }

    // DASHBOARD
    @GetMapping("/dashboard")
public String dashboard(Model model, HttpSession session) {

    if (!isAdminLoggedIn(session)) {
        return redirectToLoginWithNext("/admin/dashboard");
    }

    if (!model.containsAttribute("service")) {
        model.addAttribute("service", new ServiceModel());
    }

    model.addAttribute("services", serviceRepository.findAll());
    model.addAttribute("applications", applicationRepository.findAll());

    return "admin-dashboard";
}

    // ADD SERVICE
    @PostMapping("/services")
    public String addService(
            @Valid @ModelAttribute("service") ServiceModel service,
            BindingResult bindingResult,
            Model model,
            HttpSession session,
            RedirectAttributes redirectAttributes
    ) {

        if (!isAdminLoggedIn(session)) {
            return redirectToLoginWithNext("/admin/dashboard");
        }

        if (bindingResult.hasErrors()) {
            model.addAttribute("services", serviceRepository.findAll());
            return "admin-dashboard";
        }

        serviceRepository.save(service);

        redirectAttributes.addFlashAttribute("success", "Service added.");

        return "redirect:/admin/dashboard";
    }

    // EDIT SERVICE
    @GetMapping("/services/{id}/edit")
    public String editServicePage(
            @PathVariable String id,
            Model model,
            HttpSession session,
            RedirectAttributes redirectAttributes
    ) {

        if (!isAdminLoggedIn(session)) {
            return redirectToLoginWithNext("/admin/services/" + id + "/edit");
        }

        Optional<ServiceModel> serviceOpt = serviceRepository.findById(id);

        if (serviceOpt.isEmpty()) {
            redirectAttributes.addFlashAttribute("error", "Service not found.");
            return "redirect:/admin/dashboard";
        }

        model.addAttribute("service", serviceOpt.get());

        return "admin-service-edit";
    }

    // UPDATE SERVICE
    @PostMapping("/services/{id}")
    public String updateService(
            @PathVariable String id,
            @Valid @ModelAttribute("service") ServiceModel form,
            BindingResult bindingResult,
            HttpSession session,
            RedirectAttributes redirectAttributes,
            Model model
    ) {

        if (!isAdminLoggedIn(session)) {
            return redirectToLoginWithNext("/admin/services/" + id + "/edit");
        }

        if (bindingResult.hasErrors()) {
            model.addAttribute("service", form);
            return "admin-service-edit";
        }

        Optional<ServiceModel> existingOpt = serviceRepository.findById(id);

        if (existingOpt.isEmpty()) {
            redirectAttributes.addFlashAttribute("error", "Service not found.");
            return "redirect:/admin/dashboard";
        }

        ServiceModel existing = existingOpt.get();

        existing.setName(form.getName());
        existing.setDescription(form.getDescription());
        existing.setPrice(form.getPrice());

        serviceRepository.save(existing);

        redirectAttributes.addFlashAttribute("success", "Service updated.");

        return "redirect:/admin/dashboard";
    }

    // DELETE SERVICE
    @PostMapping("/services/{id}/delete")
    public String deleteService(
            @PathVariable String id,
            HttpSession session,
            RedirectAttributes redirectAttributes
    ) {

        if (!isAdminLoggedIn(session)) {
            return redirectToLoginWithNext("/admin/dashboard");
        }

        if (!serviceRepository.existsById(id)) {
            redirectAttributes.addFlashAttribute("error", "Service not found.");
            return "redirect:/admin/dashboard";
        }

        serviceRepository.deleteById(id);

        redirectAttributes.addFlashAttribute("success", "Service deleted.");

        return "redirect:/admin/dashboard";
    }

    // APPROVE APPLICATION
    @PostMapping("/application/{id}/approve")
public String approveApplication(@PathVariable String id, RedirectAttributes ra) {

    Optional<Application> appOpt = applicationRepository.findById(id);

    if (appOpt.isPresent()) {
        Application app = appOpt.get();
        app.setStatus("APPROVED");
        applicationRepository.save(app);
    }

    return "redirect:/admin/dashboard";
}

    // REJECT APPLICATION
    @PostMapping("/application/{id}/reject")
    public String rejectApplication(@PathVariable String id) {

        Optional<Application> appOpt = applicationRepository.findById(id);

        if (appOpt.isPresent()) {
            Application app = appOpt.get();
            app.setStatus("REJECTED");
            applicationRepository.save(app);
        }

        return "redirect:/admin/dashboard";
    }

    // DELETE APPLICATION
    @PostMapping("/application/{id}/delete")
    public String deleteApplication(
            @PathVariable String id,
            HttpSession session,
            RedirectAttributes redirectAttributes
    ) {

        if (!isAdminLoggedIn(session)) {
            return redirectToLoginWithNext("/admin/dashboard");
        }

        if (!applicationRepository.existsById(id)) {
            redirectAttributes.addFlashAttribute("error", "Application not found.");
            return "redirect:/admin/dashboard";
        }

        applicationRepository.deleteById(id);
        redirectAttributes.addFlashAttribute("success", "Application deleted.");

        return "redirect:/admin/dashboard";
    }

    // LOGOUT
    @GetMapping("/logout")
    public String logout(HttpSession session) {

        session.invalidate();

        return "redirect:/";
    }
}