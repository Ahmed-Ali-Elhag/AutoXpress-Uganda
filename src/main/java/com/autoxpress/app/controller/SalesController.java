package com.autoxpress.app.controller;

import com.autoxpress.app.dto.SaleDto;
import com.autoxpress.app.model.Inventory;
import com.autoxpress.app.model.Sale;
import com.autoxpress.app.repository.InventoryRepository;
import com.autoxpress.app.repository.SaleRepository;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.MessageSource;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Controller;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Locale;

@Controller
@RequestMapping("/sales")
public class SalesController {

    @Autowired
    private SaleRepository repo;

    @Autowired
    private InventoryRepository inventoryRepo;

    @Autowired
    private MessageSource messages;

    private String msg(String key, Locale locale, Object... args) {
        return messages.getMessage(key, args, locale);
    }

    @GetMapping({"", "/"})
    public String showSalesList(Model model) {
        List<Sale> sales = repo.findAll(Sort.by(Sort.Direction.DESC, "id"));
        List<Inventory> inventories = inventoryRepo.findAll(Sort.by(Sort.Direction.DESC, "id"));

        model.addAttribute("activePage", "sales");
        model.addAttribute("sales", sales);
        model.addAttribute("inventories", inventories);
        model.addAttribute("saleDto", new SaleDto());
        return "sales/index";
    }

    @PostMapping("/add")
    @Transactional
    public String recordSale(@Valid @ModelAttribute("saleDto") SaleDto dto,
                             BindingResult result,
                             Model model,
                             Locale locale,
                             RedirectAttributes ra) {
        if (result.hasErrors()) {
            List<Sale> sales = repo.findAll(Sort.by(Sort.Direction.DESC, "id"));
            List<Inventory> inventories = inventoryRepo.findAll(Sort.by(Sort.Direction.DESC, "id"));
            model.addAttribute("activePage", "sales");
            model.addAttribute("sales", sales);
            model.addAttribute("inventories", inventories);
            return "sales/index";
        }

        Inventory item = inventoryRepo.findById(dto.getInventoryId()).orElse(null);
        if (item == null) {
            ra.addFlashAttribute("error", msg("msg.sale.notFound", locale));
            return "redirect:/sales";
        }
        if (item.getQuantity() < dto.getQuantitySold()) {
            ra.addFlashAttribute("error",
                    msg("msg.sale.lowStock", locale, item.getItemName(), item.getQuantity(), dto.getQuantitySold()));
            return "redirect:/sales";
        }

        item.setQuantity(item.getQuantity() - dto.getQuantitySold());
        inventoryRepo.save(item);

        BigDecimal qty = BigDecimal.valueOf(dto.getQuantitySold());
        BigDecimal totalAmount = item.getResalePrice().multiply(qty);
        BigDecimal totalCost = item.getUnitCost().multiply(qty);
        BigDecimal profit = totalAmount.subtract(totalCost);

        Sale sale = new Sale();
        sale.setInventory(item);
        sale.setCustomerName(dto.getCustomerName().trim());
        sale.setCustomerType(dto.getCustomerType());
        sale.setQuantitySold(dto.getQuantitySold());
        sale.setTotalAmount(totalAmount);
        sale.setProfit(profit);
        sale.setPaymentType(dto.getPaymentType());
        sale.setSaleDate(dto.getSaleDate() != null ? dto.getSaleDate() : LocalDate.now());

        if ("CASH".equals(dto.getPaymentType())) {
            sale.setAmountPaid(totalAmount);
            sale.setBalanceDue(BigDecimal.ZERO);
            sale.setDueDate(null);
            sale.setPaymentStatus("PAID");
        } else {
            BigDecimal paid = (dto.getAmountPaid() != null && dto.getAmountPaid().compareTo(BigDecimal.ZERO) > 0)
                    ? dto.getAmountPaid() : BigDecimal.ZERO;
            if (paid.compareTo(totalAmount) > 0) {
                paid = totalAmount;
            }
            BigDecimal balance = totalAmount.subtract(paid);
            sale.setAmountPaid(paid);
            sale.setBalanceDue(balance);
            sale.setDueDate(dto.getDueDate() != null ? dto.getDueDate() : sale.getSaleDate().plusDays(30));

            if (balance.compareTo(BigDecimal.ZERO) == 0) {
                sale.setPaymentStatus("PAID");
            } else if (paid.compareTo(BigDecimal.ZERO) > 0) {
                sale.setPaymentStatus("PARTIAL");
            } else {
                sale.setPaymentStatus("PENDING");
            }
        }

        repo.save(sale);
        ra.addFlashAttribute("success", msg("msg.sale.recorded", locale, sale.getCustomerName(), item.getQuantity()));
        return "redirect:/sales";
    }

    @PostMapping("/pay/{id}")
    @Transactional
    public String recordDeferredPayment(@PathVariable Long id,
                                        @RequestParam BigDecimal paymentAmount,
                                        Locale locale,
                                        RedirectAttributes ra) {
        Sale sale = repo.findById(id).orElse(null);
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
        repo.save(sale);

        ra.addFlashAttribute("success", msg("msg.sale.paid", locale, paymentAmount, sale.getCustomerName()));
        return "redirect:/sales";
    }
}
