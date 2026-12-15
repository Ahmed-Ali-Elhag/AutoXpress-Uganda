package com.autoxpress.app.controller;

import com.autoxpress.app.dto.InventoryDto;
import com.autoxpress.app.model.Inventory;
import com.autoxpress.app.model.Sale;
import com.autoxpress.app.repository.InventoryRepository;
import com.autoxpress.app.repository.SaleRepository;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.MessageSource;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

@Controller
@RequestMapping("/inventory")
public class InventoryController {

    @Autowired
    private InventoryRepository repo;

    @Autowired
    private SaleRepository saleRepo;

    @Autowired
    private MessageSource messages;

    private String msg(String key, Locale locale, Object... args) {
        return messages.getMessage(key, args, locale);
    }

    @GetMapping({"", "/"})
    public String showInventoryList(@RequestParam(required = false) String search, Model model) {
        List<Inventory> allItems = repo.findAll(Sort.by(Sort.Direction.DESC, "id"));
        List<Inventory> items = new ArrayList<>();

        if (search != null && !search.isBlank()) {
            String keyword = search.trim().toLowerCase();
            for (Inventory item : allItems) {
                if (item.getItemName().toLowerCase().contains(keyword)
                        || item.getOriginCountry().toLowerCase().contains(keyword)) {
                    items.add(item);
                }
            }
        } else {
            items = allItems;
        }

        model.addAttribute("activePage", "inventory");
        model.addAttribute("items", items);
        model.addAttribute("search", search == null ? "" : search);
        model.addAttribute("inventoryDto", new InventoryDto());
        return "inventory/index";
    }

    @PostMapping("/add")
    public String addInventory(@Valid @ModelAttribute("inventoryDto") InventoryDto dto,
                               BindingResult result,
                               Model model,
                               Locale locale,
                               RedirectAttributes ra) {
        if (result.hasErrors()) {
            List<Inventory> items = repo.findAll(Sort.by(Sort.Direction.DESC, "id"));
            model.addAttribute("activePage", "inventory");
            model.addAttribute("items", items);
            model.addAttribute("search", "");
            return "inventory/index";
        }

        Inventory item = new Inventory(
                dto.getItemName().trim(),
                dto.getCategory(),
                dto.getVehicleSize().trim(),
                dto.getOriginCountry(),
                dto.getQuantity(),
                dto.getUnitCost(),
                dto.getResalePrice(),
                dto.getArrivalDate()
        );
        repo.save(item);
        ra.addFlashAttribute("success", msg("msg.inv.added", locale, item.getItemName()));
        return "redirect:/inventory";
    }

    @GetMapping("/edit/{id}")
    public String showEditPage(@PathVariable Long id, Model model, Locale locale, RedirectAttributes ra) {
        Inventory item = repo.findById(id).orElse(null);
        if (item == null) {
            ra.addFlashAttribute("error", msg("msg.sale.notFound", locale));
            return "redirect:/inventory";
        }
        model.addAttribute("activePage", "inventory");
        model.addAttribute("itemId", item.getId());
        model.addAttribute("inventoryDto", InventoryDto.fromEntity(item));
        return "inventory/edit";
    }

    @PostMapping("/edit/{id}")
    public String updateInventory(@PathVariable Long id,
                                  @Valid @ModelAttribute("inventoryDto") InventoryDto dto,
                                  BindingResult result,
                                  Model model,
                                  Locale locale,
                                  RedirectAttributes ra) {
        Inventory item = repo.findById(id).orElse(null);
        if (item == null) {
            ra.addFlashAttribute("error", msg("msg.sale.notFound", locale));
            return "redirect:/inventory";
        }
        if (result.hasErrors()) {
            model.addAttribute("activePage", "inventory");
            model.addAttribute("itemId", id);
            return "inventory/edit";
        }

        item.setItemName(dto.getItemName().trim());
        item.setCategory(dto.getCategory());
        item.setVehicleSize(dto.getVehicleSize().trim());
        item.setOriginCountry(dto.getOriginCountry());
        item.setQuantity(dto.getQuantity());
        item.setUnitCost(dto.getUnitCost());
        item.setResalePrice(dto.getResalePrice());
        item.setArrivalDate(dto.getArrivalDate());
        repo.save(item);

        ra.addFlashAttribute("success", msg("msg.inv.updated", locale, item.getItemName()));
        return "redirect:/inventory";
    }

    @PostMapping("/restock/{id}")
    public String restockInventory(@PathVariable Long id,
                                   @RequestParam Integer addQty,
                                   Locale locale,
                                   RedirectAttributes ra) {
        Inventory item = repo.findById(id).orElse(null);
        if (item == null || addQty == null || addQty < 1) {
            ra.addFlashAttribute("error", msg("msg.inv.invalidRestock", locale));
            return "redirect:/inventory";
        }
        item.setQuantity(item.getQuantity() + addQty);
        repo.save(item);
        ra.addFlashAttribute("success", msg("msg.inv.restocked", locale, addQty, item.getItemName()));
        return "redirect:/inventory";
    }

    @PostMapping("/delete/{id}")
    public String deleteInventory(@PathVariable Long id, Locale locale, RedirectAttributes ra) {
        List<Sale> allSales = saleRepo.findAll();
        for (Sale sale : allSales) {
            if (sale.getInventory() != null && id.equals(sale.getInventory().getId())) {
                ra.addFlashAttribute("error", msg("msg.inv.cannotDelete", locale));
                return "redirect:/inventory";
            }
        }
        repo.deleteById(id);
        ra.addFlashAttribute("success", msg("msg.inv.deleted", locale));
        return "redirect:/inventory";
    }
}
