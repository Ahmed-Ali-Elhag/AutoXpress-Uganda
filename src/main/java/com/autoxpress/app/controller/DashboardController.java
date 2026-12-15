package com.autoxpress.app.controller;

import com.autoxpress.app.model.Inventory;
import com.autoxpress.app.model.Sale;
import com.autoxpress.app.model.TireClinic;
import com.autoxpress.app.repository.InventoryRepository;
import com.autoxpress.app.repository.SaleRepository;
import com.autoxpress.app.repository.TireClinicRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

@Controller
public class DashboardController {

    @Autowired
    private InventoryRepository inventoryRepo;

    @Autowired
    private SaleRepository saleRepo;

    @Autowired
    private TireClinicRepository clinicRepo;

    @GetMapping("/")
    public String showDashboard(Model model) {
        List<Inventory> allItems = inventoryRepo.findAll(Sort.by(Sort.Direction.ASC, "quantity"));
        List<Sale> allSales = saleRepo.findAll(Sort.by(Sort.Direction.ASC, "dueDate"));
        List<TireClinic> allClinicLogs = clinicRepo.findAll();

        BigDecimal inventoryValue = BigDecimal.ZERO;
        int totalUnits = 0;
        List<Inventory> lowStockItems = new ArrayList<>();
        for (Inventory item : allItems) {
            inventoryValue = inventoryValue.add(item.getTotalCostValue());
            totalUnits += item.getQuantity();
            if (item.getQuantity() <= 5) {
                lowStockItems.add(item);
            }
        }

        BigDecimal cashSales = BigDecimal.ZERO;
        BigDecimal totalProfit = BigDecimal.ZERO;
        BigDecimal deferredBalances = BigDecimal.ZERO;
        List<Sale> deferredSales = new ArrayList<>();
        for (Sale sale : allSales) {
            if ("CASH".equals(sale.getPaymentType()) && sale.getAmountPaid() != null) {
                cashSales = cashSales.add(sale.getAmountPaid());
            }
            if (sale.getProfit() != null) {
                totalProfit = totalProfit.add(sale.getProfit());
            }
            if (sale.getBalanceDue() != null && sale.getBalanceDue().compareTo(BigDecimal.ZERO) > 0) {
                deferredBalances = deferredBalances.add(sale.getBalanceDue());
                deferredSales.add(sale);
            }
        }

        BigDecimal clinicRevenue = BigDecimal.ZERO;
        for (TireClinic log : allClinicLogs) {
            if (log.getServiceFee() != null) {
                clinicRevenue = clinicRevenue.add(log.getServiceFee());
            }
        }

        model.addAttribute("activePage", "dashboard");
        model.addAttribute("inventoryValue", inventoryValue);
        model.addAttribute("totalUnits", totalUnits);
        model.addAttribute("lowStockCount", lowStockItems.size());
        model.addAttribute("cashSales", cashSales);
        model.addAttribute("totalProfit", totalProfit);
        model.addAttribute("deferredBalances", deferredBalances);
        model.addAttribute("clinicRevenue", clinicRevenue);
        model.addAttribute("lowStockItems", lowStockItems);
        model.addAttribute("deferredSales", deferredSales);
        return "dashboard";
    }
}
