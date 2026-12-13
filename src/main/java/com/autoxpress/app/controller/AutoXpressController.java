package com.autoxpress.app.controller;

import com.autoxpress.app.model.Inventory;
import com.autoxpress.app.model.LoginUser;
import com.autoxpress.app.model.Sale;
import com.autoxpress.app.model.TireClinic;
import com.autoxpress.app.repository.InventoryRepository;
import com.autoxpress.app.repository.LoginRepository;
import com.autoxpress.app.repository.SaleRepository;
import com.autoxpress.app.repository.TireClinicRepository;
import jakarta.servlet.http.HttpSession;
import org.springframework.context.MessageSource;
import org.springframework.stereotype.Controller;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Locale;

/**
 * Single minimalist Spring MVC Controller serving bilingual (EN / AR) HTML views (Thymeleaf)
 * with simple session-based login (username: root, password: root).
 */
@Controller
public class AutoXpressController {

    private final InventoryRepository inventoryRepo;
    private final SaleRepository saleRepo;
    private final TireClinicRepository clinicRepo;
    private final LoginRepository loginRepo;
    private final MessageSource messages;

    public AutoXpressController(InventoryRepository inventoryRepo,
                                SaleRepository saleRepo,
                                TireClinicRepository clinicRepo,
                                LoginRepository loginRepo,
                                MessageSource messages) {
        this.inventoryRepo = inventoryRepo;
        this.saleRepo = saleRepo;
        this.clinicRepo = clinicRepo;
        this.loginRepo = loginRepo;
        this.messages = messages;
    }

    private String msg(String key, Locale locale, Object... args) {
        return messages.getMessage(key, args, locale);
    }

    // ==================== 0. AUTHENTICATION & PASSWORD (MySQL `login` table) ====================

    @GetMapping("/login")
    public String loginPage(HttpSession session) {
        if (Boolean.TRUE.equals(session.getAttribute("LOGGED_IN"))) {
            return "redirect:/";
        }
        return "login";
    }

    @PostMapping("/login")
    public String doLogin(@RequestParam String username,
                          @RequestParam String password,
                          HttpSession session,
                          Locale locale,
                          RedirectAttributes ra) {
        LoginUser user = loginRepo.findByUsernameAndPassword(username.trim(), password).orElse(null);
        if (user != null) {
            session.setAttribute("LOGGED_IN", true);
            session.setAttribute("USERNAME", user.getUsername());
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
        return "password";
    }

    @PostMapping("/password")
    @Transactional
    public String changePassword(@RequestParam String currentPassword,
                                 @RequestParam String newPassword,
                                 @RequestParam String confirmPassword,
                                 HttpSession session,
                                 Locale locale,
                                 RedirectAttributes ra) {
        String username = (String) session.getAttribute("USERNAME");
        LoginUser user = (username != null) ? loginRepo.findByUsername(username).orElse(null) : null;

        if (user == null || !user.getPassword().equals(currentPassword)) {
            ra.addFlashAttribute("error", msg("pass.wrongCurrent", locale));
            return "redirect:/password";
        }
        if (newPassword == null || newPassword.isBlank()) {
            ra.addFlashAttribute("error", msg("pass.emptyNew", locale));
            return "redirect:/password";
        }
        if (!newPassword.equals(confirmPassword)) {
            ra.addFlashAttribute("error", msg("pass.mismatch", locale));
            return "redirect:/password";
        }

        user.setPassword(newPassword);
        loginRepo.save(user);
        ra.addFlashAttribute("success", msg("pass.updated", locale));
        return "redirect:/password";
    }

    // ==================== 1. DASHBOARD ====================

    @GetMapping("/")
    public String dashboard(Model model) {
        List<Inventory> allItems = inventoryRepo.findAll();
        BigDecimal inventoryValue = allItems.stream()
                .map(Inventory::getTotalCostValue)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
        int totalUnits = allItems.stream().mapToInt(Inventory::getQuantity).sum();

        List<Inventory> lowStockItems = inventoryRepo.findByQuantityLessThanEqualOrderByQuantityAsc(5);
        List<Sale> deferredSales = saleRepo.findByBalanceDueGreaterThanOrderByDueDateAsc(BigDecimal.ZERO);

        model.addAttribute("activePage", "dashboard");
        model.addAttribute("inventoryValue", inventoryValue);
        model.addAttribute("totalUnits", totalUnits);
        model.addAttribute("lowStockCount", lowStockItems.size());
        model.addAttribute("cashSales", saleRepo.sumCashSales());
        model.addAttribute("totalProfit", saleRepo.sumTotalProfit());
        model.addAttribute("deferredBalances", saleRepo.sumDeferredBalances());
        model.addAttribute("clinicRevenue", clinicRepo.sumTotalClinicRevenue());
        model.addAttribute("lowStockItems", lowStockItems);
        model.addAttribute("deferredSales", deferredSales);
        return "dashboard";
    }

    // ==================== 2. INVENTORIES ("Acquire" Book) ====================

    @GetMapping("/inventory")
    public String inventoryPage(@RequestParam(required = false) String search, Model model) {
        List<Inventory> items = (search != null && !search.isBlank())
                ? inventoryRepo.findByItemNameContainingIgnoreCaseOrOriginCountryContainingIgnoreCaseOrderByIdDesc(
                        search.trim(), search.trim())
                : inventoryRepo.findAllByOrderByIdDesc();

        model.addAttribute("activePage", "inventory");
        model.addAttribute("items", items);
        model.addAttribute("search", search == null ? "" : search);
        model.addAttribute("today", LocalDate.now());
        return "inventory";
    }

    @PostMapping("/inventory/add")
    public String addInventory(@RequestParam String itemName,
                               @RequestParam String category,
                               @RequestParam String vehicleSize,
                               @RequestParam String originCountry,
                               @RequestParam Integer quantity,
                               @RequestParam BigDecimal unitCost,
                               @RequestParam BigDecimal resalePrice,
                               @RequestParam(required = false) LocalDate arrivalDate,
                               Locale locale,
                               RedirectAttributes ra) {
        if (quantity == null || quantity < 1) {
            ra.addFlashAttribute("error", msg("msg.inv.invalidQty", locale));
            return "redirect:/inventory";
        }
        LocalDate date = (arrivalDate != null) ? arrivalDate : LocalDate.now();
        Inventory item = new Inventory(itemName.trim(), category, vehicleSize.trim(), originCountry,
                quantity, unitCost, resalePrice, date);
        inventoryRepo.save(item);
        ra.addFlashAttribute("success", msg("msg.inv.added", locale, item.getItemName()));
        return "redirect:/inventory";
    }

    @PostMapping("/inventory/restock/{id}")
    public String restockInventory(@PathVariable Long id,
                                   @RequestParam Integer addQty,
                                   Locale locale,
                                   RedirectAttributes ra) {
        Inventory item = inventoryRepo.findById(id).orElse(null);
        if (item == null || addQty == null || addQty < 1) {
            ra.addFlashAttribute("error", msg("msg.inv.invalidRestock", locale));
            return "redirect:/inventory";
        }
        item.setQuantity(item.getQuantity() + addQty);
        inventoryRepo.save(item);
        ra.addFlashAttribute("success", msg("msg.inv.restocked", locale, addQty, item.getItemName()));
        return "redirect:/inventory";
    }

    @PostMapping("/inventory/delete/{id}")
    public String deleteInventory(@PathVariable Long id, Locale locale, RedirectAttributes ra) {
        if (saleRepo.existsByInventoryId(id)) {
            ra.addFlashAttribute("error", msg("msg.inv.cannotDelete", locale));
            return "redirect:/inventory";
        }
        inventoryRepo.deleteById(id);
        ra.addFlashAttribute("success", msg("msg.inv.deleted", locale));
        return "redirect:/inventory";
    }

    // ==================== 3. SALES ("Sales" Book) ====================

    @GetMapping("/sales")
    public String salesPage(Model model) {
        model.addAttribute("activePage", "sales");
        model.addAttribute("sales", saleRepo.findAllByOrderBySaleDateDescIdDesc());
        model.addAttribute("inventories", inventoryRepo.findAllByOrderByIdDesc());
        model.addAttribute("today", LocalDate.now());
        model.addAttribute("defaultDueDate", LocalDate.now().plusDays(30));
        return "sales";
    }

    @PostMapping("/sales/add")
    @Transactional
    public String recordSale(@RequestParam Long inventoryId,
                             @RequestParam String customerName,
                             @RequestParam String customerType,
                             @RequestParam Integer quantitySold,
                             @RequestParam String paymentType,
                             @RequestParam(required = false) BigDecimal amountPaid,
                             @RequestParam(required = false) LocalDate dueDate,
                             @RequestParam(required = false) LocalDate saleDate,
                             Locale locale,
                             RedirectAttributes ra) {
        Inventory item = inventoryRepo.findById(inventoryId).orElse(null);
        if (item == null) {
            ra.addFlashAttribute("error", msg("msg.sale.notFound", locale));
            return "redirect:/sales";
        }
        if (quantitySold == null || quantitySold < 1) {
            ra.addFlashAttribute("error", msg("msg.sale.invalidQty", locale));
            return "redirect:/sales";
        }
        if (item.getQuantity() < quantitySold) {
            ra.addFlashAttribute("error",
                    msg("msg.sale.lowStock", locale, item.getItemName(), item.getQuantity(), quantitySold));
            return "redirect:/sales";
        }

        // Deduct stock from inventories table
        item.setQuantity(item.getQuantity() - quantitySold);
        inventoryRepo.save(item);

        // Calculate sale totals and profit
        BigDecimal qty = BigDecimal.valueOf(quantitySold);
        BigDecimal totalAmount = item.getResalePrice().multiply(qty);
        BigDecimal totalCost = item.getUnitCost().multiply(qty);
        BigDecimal profit = totalAmount.subtract(totalCost);

        Sale sale = new Sale();
        sale.setInventory(item);
        sale.setCustomerName(customerName.trim());
        sale.setCustomerType(customerType);
        sale.setQuantitySold(quantitySold);
        sale.setTotalAmount(totalAmount);
        sale.setProfit(profit);
        sale.setPaymentType(paymentType);
        sale.setSaleDate(saleDate != null ? saleDate : LocalDate.now());

        if ("CASH".equals(paymentType)) {
            sale.setAmountPaid(totalAmount);
            sale.setBalanceDue(BigDecimal.ZERO);
            sale.setDueDate(null);
            sale.setPaymentStatus("PAID");
        } else {
            BigDecimal paid = (amountPaid != null && amountPaid.compareTo(BigDecimal.ZERO) > 0)
                    ? amountPaid : BigDecimal.ZERO;
            if (paid.compareTo(totalAmount) > 0) {
                paid = totalAmount;
            }
            BigDecimal balance = totalAmount.subtract(paid);
            sale.setAmountPaid(paid);
            sale.setBalanceDue(balance);
            sale.setDueDate(dueDate != null ? dueDate : sale.getSaleDate().plusDays(30));

            if (balance.compareTo(BigDecimal.ZERO) == 0) {
                sale.setPaymentStatus("PAID");
            } else if (paid.compareTo(BigDecimal.ZERO) > 0) {
                sale.setPaymentStatus("PARTIAL");
            } else {
                sale.setPaymentStatus("PENDING");
            }
        }

        saleRepo.save(sale);
        ra.addFlashAttribute("success", msg("msg.sale.recorded", locale, sale.getCustomerName(), item.getQuantity()));
        return "redirect:/sales";
    }

    @PostMapping("/sales/pay/{id}")
    @Transactional
    public String recordDeferredPayment(@PathVariable Long id,
                                        @RequestParam BigDecimal paymentAmount,
                                        Locale locale,
                                        RedirectAttributes ra) {
        Sale sale = saleRepo.findById(id).orElse(null);
        if (sale == null) {
            ra.addFlashAttribute("error", msg("msg.sale.recordNotFound", locale));
            return "redirect:/sales";
        }
        if (paymentAmount == null || paymentAmount.compareTo(BigDecimal.ZERO) <= 0) {
            ra.addFlashAttribute("error", msg("msg.sale.invalidPay", locale));
            return "redirect:/sales";
        }
        if (paymentAmount.compareTo(sale.getBalanceDue()) > 0) {
            ra.addFlashAttribute("error", msg("msg.sale.exceedsBal", locale, sale.getBalanceDue()));
            return "redirect:/sales";
        }

        sale.setAmountPaid(sale.getAmountPaid().add(paymentAmount));
        sale.setBalanceDue(sale.getTotalAmount().subtract(sale.getAmountPaid()));
        sale.setPaymentStatus(sale.getBalanceDue().compareTo(BigDecimal.ZERO) == 0 ? "PAID" : "PARTIAL");
        saleRepo.save(sale);

        ra.addFlashAttribute("success", msg("msg.sale.paid", locale, paymentAmount, sale.getCustomerName()));
        return "redirect:/sales";
    }

    // ==================== 4. TIRE CLINIC ("Tire Clinic" Book) ====================

    @GetMapping("/clinic")
    public String clinicPage(Model model) {
        model.addAttribute("activePage", "clinic");
        model.addAttribute("logs", clinicRepo.findAllByOrderByServiceDateDescIdDesc());
        model.addAttribute("today", LocalDate.now());
        return "clinic";
    }

    @PostMapping("/clinic/add")
    public String addClinicLog(@RequestParam String motoristName,
                               @RequestParam String motoristPhone,
                               @RequestParam String vehicleReg,
                               @RequestParam String damageDescription,
                               @RequestParam String serviceDone,
                               @RequestParam BigDecimal serviceFee,
                               @RequestParam String paymentStatus,
                               @RequestParam(required = false) LocalDate serviceDate,
                               Locale locale,
                               RedirectAttributes ra) {
        LocalDate date = (serviceDate != null) ? serviceDate : LocalDate.now();
        TireClinic log = new TireClinic(motoristName.trim(), motoristPhone.trim(),
                vehicleReg.trim().toUpperCase(), damageDescription.trim(),
                serviceDone.trim(), serviceFee, paymentStatus, date);
        clinicRepo.save(log);
        ra.addFlashAttribute("success", msg("msg.clinic.added", locale, log.getVehicleReg()));
        return "redirect:/clinic";
    }

    @PostMapping("/clinic/pay/{id}")
    public String markClinicPaid(@PathVariable Long id, Locale locale, RedirectAttributes ra) {
        TireClinic log = clinicRepo.findById(id).orElse(null);
        if (log != null) {
            log.setPaymentStatus("PAID");
            clinicRepo.save(log);
            ra.addFlashAttribute("success", msg("msg.clinic.paid", locale, log.getVehicleReg()));
        }
        return "redirect:/clinic";
    }
}
