package com.autoxpress.app.controller;

import com.autoxpress.app.dto.TireClinicDto;
import com.autoxpress.app.model.TireClinic;
import com.autoxpress.app.repository.TireClinicRepository;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.MessageSource;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.time.LocalDate;
import java.util.List;
import java.util.Locale;

@Controller
@RequestMapping("/clinic")
public class ClinicController {

    @Autowired
    private TireClinicRepository repo;

    @Autowired
    private MessageSource messages;

    private String msg(String key, Locale locale, Object... args) {
        return messages.getMessage(key, args, locale);
    }

    @GetMapping({"", "/"})
    public String showClinicList(Model model) {
        List<TireClinic> logs = repo.findAll(Sort.by(Sort.Direction.DESC, "id"));

        model.addAttribute("activePage", "clinic");
        model.addAttribute("logs", logs);
        model.addAttribute("clinicDto", new TireClinicDto());
        return "clinic/index";
    }

    @PostMapping("/add")
    public String addClinicLog(@Valid @ModelAttribute("clinicDto") TireClinicDto dto,
                               BindingResult result,
                               Model model,
                               Locale locale,
                               RedirectAttributes ra) {
        if (result.hasErrors()) {
            List<TireClinic> logs = repo.findAll(Sort.by(Sort.Direction.DESC, "id"));
            model.addAttribute("activePage", "clinic");
            model.addAttribute("logs", logs);
            return "clinic/index";
        }

        LocalDate date = (dto.getServiceDate() != null) ? dto.getServiceDate() : LocalDate.now();
        TireClinic log = new TireClinic(
                dto.getMotoristName().trim(),
                dto.getMotoristPhone().trim(),
                dto.getVehicleReg().trim().toUpperCase(),
                dto.getDamageDescription().trim(),
                dto.getServiceDone().trim(),
                dto.getServiceFee(),
                dto.getPaymentStatus(),
                date
        );
        repo.save(log);
        ra.addFlashAttribute("success", msg("msg.clinic.added", locale, log.getVehicleReg()));
        return "redirect:/clinic";
    }

    @PostMapping("/pay/{id}")
    public String markClinicPaid(@PathVariable Long id, Locale locale, RedirectAttributes ra) {
        TireClinic log = repo.findById(id).orElse(null);
        if (log != null) {
            log.setPaymentStatus("PAID");
            repo.save(log);
            ra.addFlashAttribute("success", msg("msg.clinic.paid", locale, log.getVehicleReg()));
        }
        return "redirect:/clinic";
    }
}
