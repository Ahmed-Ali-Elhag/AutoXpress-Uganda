package com.autoxpress.app.config;

import com.autoxpress.app.model.Inventory;
import com.autoxpress.app.model.LoginUser;
import com.autoxpress.app.model.Sale;
import com.autoxpress.app.model.TireClinic;
import com.autoxpress.app.repository.InventoryRepository;
import com.autoxpress.app.repository.LoginRepository;
import com.autoxpress.app.repository.SaleRepository;
import com.autoxpress.app.repository.TireClinicRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.time.LocalDate;

/**
 * Inserts simple, realistic Kisenyi/Kampala sample rows ONLY when the database is empty.
 */
@Component
@ConditionalOnProperty(name = "autoxpress.seed.enabled", havingValue = "true", matchIfMissing = true)
public class DataSeeder implements CommandLineRunner {

    private final InventoryRepository inventoryRepo;
    private final SaleRepository saleRepo;
    private final TireClinicRepository clinicRepo;
    private final LoginRepository loginRepo;

    public DataSeeder(InventoryRepository inventoryRepo,
                      SaleRepository saleRepo,
                      TireClinicRepository clinicRepo,
                      LoginRepository loginRepo) {
        this.inventoryRepo = inventoryRepo;
        this.saleRepo = saleRepo;
        this.clinicRepo = clinicRepo;
        this.loginRepo = loginRepo;
    }

    @Override
    public void run(String... args) {
        // Always ensure default login account (root / root) exists in the `login` table
        if (loginRepo.count() == 0) {
            loginRepo.save(new LoginUser("root", "root"));
        }

        if (inventoryRepo.count() > 0) {
            return;
        }

        LocalDate today = LocalDate.now();

        // 5 Sample Inventory Items covering Italy, Germany, Japan, Kenya, and China
        Inventory pirelli = inventoryRepo.save(new Inventory(
                "Pirelli Scorpion All-Season", "NEW_TIRE", "265/65 R17 (Prado / Hilux)",
                "Italy", 16, new BigDecimal("480000"), new BigDecimal("650000"), today.minusDays(14)));

        Inventory boschPads = inventoryRepo.save(new Inventory(
                "Bosch Ceramic Brake Pads", "SPARE_PART", "Toyota Prado / Fortuner",
                "Germany", 12, new BigDecimal("135000"), new BigDecimal("215000"), today.minusDays(10)));

        Inventory yokohama = inventoryRepo.save(new Inventory(
                "Yokohama BluEarth (Used Grade-A)", "USED_TIRE", "195/65 R15 (Fielder / Wish)",
                "Japan", 4, new BigDecimal("110000"), new BigDecimal("185000"), today.minusDays(8)));

        Inventory battery = inventoryRepo.save(new Inventory(
                "Chloride Exide 75Ah Battery", "SPARE_PART", "Universal SUV / Pickup",
                "Kenya", 10, new BigDecimal("290000"), new BigDecimal("395000"), today.minusDays(5)));

        Inventory linglong = inventoryRepo.save(new Inventory(
                "Linglong CrossWind A/T", "NEW_TIRE", "205/70 R15 (Toyota HiAce)",
                "China", 3, new BigDecimal("215000"), new BigDecimal("315000"), today.minusDays(3)));

        // 2 Sample Sales (1 Cash Individual, 1 Deferred Organization)
        Sale cashSale = new Sale();
        cashSale.setInventory(yokohama);
        cashSale.setCustomerName("Mukasa Ronald");
        cashSale.setCustomerType("INDIVIDUAL");
        cashSale.setQuantitySold(2);
        cashSale.setTotalAmount(new BigDecimal("370000"));
        cashSale.setProfit(new BigDecimal("150000"));
        cashSale.setPaymentType("CASH");
        cashSale.setAmountPaid(new BigDecimal("370000"));
        cashSale.setBalanceDue(BigDecimal.ZERO);
        cashSale.setPaymentStatus("PAID");
        cashSale.setSaleDate(today);
        saleRepo.save(cashSale);

        Sale creditSale = new Sale();
        creditSale.setInventory(pirelli);
        creditSale.setCustomerName("Nile Safari Tours Ltd");
        creditSale.setCustomerType("ORGANIZATION");
        creditSale.setQuantitySold(4);
        creditSale.setTotalAmount(new BigDecimal("2600000"));
        creditSale.setProfit(new BigDecimal("680000"));
        creditSale.setPaymentType("DEFERRED");
        creditSale.setAmountPaid(new BigDecimal("1000000"));
        creditSale.setBalanceDue(new BigDecimal("1600000"));
        creditSale.setDueDate(today.plusDays(20));
        creditSale.setPaymentStatus("PARTIAL");
        creditSale.setSaleDate(today.minusDays(2));
        saleRepo.save(creditSale);

        // 2 Sample Tire Clinic Logs
        clinicRepo.save(new TireClinic(
                "Byaruhanga Moses", "+256 774 229811", "UAY 910C",
                "Sidewall cut on rear-left tire", "Hot vulcanization patch & wheel balancing",
                new BigDecimal("95000"), "PAID", today));

        clinicRepo.save(new TireClinic(
                "Kisenyi Transporters SACCO", "+256 752 339014", "UBM 224T",
                "Bent steel rim & slow air leak", "Hydraulic rim straightening & bead reseal",
                new BigDecimal("110000"), "DEFERRED", today.minusDays(1)));
    }
}
