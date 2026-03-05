
package com.janseva.controller;

import com.janseva.repository.ServiceRepository;
import com.janseva.model.ServiceModel;

import jakarta.servlet.http.HttpSession;

import java.util.List;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;

import com.janseva.repository.ApplicationRepository;
import com.janseva.model.Application;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
public class ServiceController {

 @Autowired
 ServiceRepository serviceRepository;

    @GetMapping("/services")
    public String services(Model model, HttpSession session) {

        List<ServiceModel> services = serviceRepository.findAll();
        model.addAttribute("services", services);

        Object user = session.getAttribute("user");

        if (user == null) {
            model.addAttribute("username", "Guest");
        } else {
            String username = user.toString();
            model.addAttribute("username", username);
            model.addAttribute("userApplications", applicationRepository.findByUsername(username));
        }

        return "services";
    }
 


    @Autowired
    private ApplicationRepository applicationRepository;

    @PostMapping("/apply")
    public String applyService(
            @RequestParam String serviceId,
            @RequestParam String phone,
            HttpSession session
    ) {

        String username = (String) session.getAttribute("user");

        if (username == null || username.isBlank()) {
            return "redirect:/login";
        }

        Application app = new Application();
        app.setServiceId(serviceId);
        app.setUsername(username);
        app.setPhone(phone);
        app.setStatus("PENDING");

        applicationRepository.save(app);

        return "redirect:/services";
    }

}
