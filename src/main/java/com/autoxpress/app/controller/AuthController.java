package com.autoxpress.app.controller;

import com.autoxpress.app.dto.LoginDto;
import com.autoxpress.app.dto.PasswordDto;
import com.autoxpress.app.model.LoginUser;
import com.autoxpress.app.repository.LoginRepository;
import jakarta.servlet.http.HttpSession;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.MessageSource;
import org.springframework.stereotype.Controller;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.List;
import java.util.Locale;

@Controller
public class AuthController {

    @Autowired
    private LoginRepository repo;

    @Autowired
    private MessageSource messages;

    private String msg(String key, Locale locale, Object... args) {
        return messages.getMessage(key, args, locale);
    }

    @GetMapping("/login")
    public String loginPage(HttpSession session, Model model) {
        if (Boolean.TRUE.equals(session.getAttribute("LOGGED_IN"))) {
            return "redirect:/";
        }
        model.addAttribute("loginDto", new LoginDto());
        return "login";
    }

    @PostMapping("/login")
    public String doLogin(@Valid @ModelAttribute("loginDto") LoginDto dto,
                          BindingResult result,
                          HttpSession session,
                          Locale locale,
                          RedirectAttributes ra) {
        if (result.hasErrors()) {
            return "login";
        }
        String inputUser = dto.getUsername().trim();
        LoginUser matched = null;
        List<LoginUser> users = repo.findAll();
        for (LoginUser u : users) {
            if (u.getUsername().equals(inputUser) && u.getPassword().equals(dto.getPassword())) {
                matched = u;
                break;
            }
        }
        if (matched != null) {
            session.setAttribute("LOGGED_IN", true);
            session.setAttribute("USERNAME", matched.getUsername());
            return "redirect:/";
        }
        ra.addFlashAttribute("error", msg("login.invalid", locale));
        return "redirect:/login";
    }

    @PostMapping("/logout")
    public String doLogout(HttpSession session, Locale locale, RedirectAttributes ra) {
        session.invalidate();
        ra.addFlashAttribute("success", msg("login.loggedOut", locale));
        return "redirect:/login";
    }

    @GetMapping("/password")
    public String passwordPage(HttpSession session, Model model) {
        model.addAttribute("currentUsername", session.getAttribute("USERNAME"));
        model.addAttribute("passwordDto", new PasswordDto());
        return "password";
    }

    @PostMapping("/password")
    @Transactional
    public String changePassword(@Valid @ModelAttribute("passwordDto") PasswordDto dto,
                                 BindingResult result,
                                 HttpSession session,
                                 Model model,
                                 Locale locale,
                                 RedirectAttributes ra) {
        if (result.hasErrors()) {
            model.addAttribute("currentUsername", session.getAttribute("USERNAME"));
            return "password";
        }
        String username = (String) session.getAttribute("USERNAME");
        LoginUser user = null;
        if (username != null) {
            List<LoginUser> users = repo.findAll();
            for (LoginUser u : users) {
                if (u.getUsername().equals(username)) {
                    user = u;
                    break;
                }
            }
        }

        if (user == null || !user.getPassword().equals(dto.getCurrentPassword())) {
            ra.addFlashAttribute("error", msg("pass.wrongCurrent", locale));
            return "redirect:/password";
        }
        if (!dto.getNewPassword().equals(dto.getConfirmPassword())) {
            ra.addFlashAttribute("error", msg("pass.mismatch", locale));
            return "redirect:/password";
        }

        user.setPassword(dto.getNewPassword());
        repo.save(user);
        ra.addFlashAttribute("success", msg("pass.updated", locale));
        return "redirect:/password";
    }
}
