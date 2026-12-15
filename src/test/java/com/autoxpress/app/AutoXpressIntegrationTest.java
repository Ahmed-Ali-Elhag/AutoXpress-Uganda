package com.autoxpress.app;

import com.autoxpress.app.model.Inventory;
import com.autoxpress.app.model.LoginUser;
import com.autoxpress.app.model.Sale;
import com.autoxpress.app.repository.InventoryRepository;
import com.autoxpress.app.repository.LoginRepository;
import com.autoxpress.app.repository.SaleRepository;
import com.autoxpress.app.repository.TireClinicRepository;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.mock.web.MockHttpSession;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;

import static org.assertj.core.api.Assertions.assertThat;
import static org.hamcrest.Matchers.containsString;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
@Transactional
class AutoXpressIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private InventoryRepository inventoryRepo;

    @Autowired
    private SaleRepository saleRepo;

    @Autowired
    private TireClinicRepository clinicRepo;

    @Autowired
    private LoginRepository loginRepo;

    private MockHttpSession loggedInSession() {
        MockHttpSession session = new MockHttpSession();
        session.setAttribute("LOGGED_IN", true);
        session.setAttribute("USERNAME", "root");
        return session;
    }

    @Test
    void shouldAuthenticateFromDatabaseChangePasswordAndSwitchLanguages() throws Exception {
        loginRepo.save(new LoginUser("root", "root"));

        // Unauthenticated request must redirect to /login
        mockMvc.perform(get("/"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/login"));

        // Wrong credentials rejected
        mockMvc.perform(post("/login")
                        .param("username", "root")
                        .param("password", "wrong"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/login"))
                .andExpect(flash().attributeExists("error"));

        // Valid database credentials succeed
        MockHttpSession session = new MockHttpSession();
        mockMvc.perform(post("/login")
                        .session(session)
                        .param("username", "root")
                        .param("password", "root"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/"));

        // Change password in DB via /password
        mockMvc.perform(post("/password")
                        .session(session)
                        .param("currentPassword", "root")
                        .param("newPassword", "kampala2026")
                        .param("confirmPassword", "kampala2026"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/password"))
                .andExpect(flash().attributeExists("success"));

        assertThat(loginRepo.findAll().getFirst().getPassword()).isEqualTo("kampala2026");

        // Old password now fails; new password succeeds
        mockMvc.perform(post("/login")
                        .param("username", "root")
                        .param("password", "root"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/login"))
                .andExpect(flash().attributeExists("error"));

        mockMvc.perform(post("/login")
                        .param("username", "root")
                        .param("password", "kampala2026"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/"));

        // Default language is English (LTR) & default theme is Light Mode
        mockMvc.perform(get("/").session(session))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("dir=\"ltr\"")))
                .andExpect(content().string(containsString("data-theme=\"light\"")));

        // Switch to Dark Mode and Arabic (RTL)
        mockMvc.perform(get("/").session(session).param("lang", "ar").param("theme", "dark"))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("dir=\"rtl\"")))
                .andExpect(content().string(containsString("data-theme=\"dark\"")))
                .andExpect(content().string(containsString("لوحة العمليات الرئيسية")));
    }

    @Test
    void shouldDeductStockPreventOversellingAndSettleDeferredSale() throws Exception {
        MockHttpSession session = loggedInSession();
        Inventory tire = inventoryRepo.save(new Inventory(
                "Pirelli Test", "NEW_TIRE", "265/65 R17", "Italy",
                5, new BigDecimal("400000"), new BigDecimal("550000"), LocalDate.now()));

        // Invalid SaleDto (blank customerName, quantity 0) returns sales view with BindingResult errors
        mockMvc.perform(post("/sales/add").session(session)
                        .param("inventoryId", tire.getId().toString())
                        .param("customerName", "")
                        .param("customerType", "INDIVIDUAL")
                        .param("quantitySold", "0")
                        .param("paymentType", "CASH"))
                .andExpect(status().isOk())
                .andExpect(view().name("sales/index"))
                .andExpect(model().attributeHasFieldErrors("saleDto", "customerName", "quantitySold"));

        // Oversell attempt (6 > 5) rejected
        mockMvc.perform(post("/sales/add").session(session)
                        .param("inventoryId", tire.getId().toString())
                        .param("customerName", "Test Fleet")
                        .param("customerType", "ORGANIZATION")
                        .param("quantitySold", "6")
                        .param("paymentType", "CASH"))
                .andExpect(status().is3xxRedirection())
                .andExpect(flash().attributeExists("error"));
        assertThat(inventoryRepo.findById(tire.getId()).orElseThrow().getQuantity()).isEqualTo(5);

        // Valid Deferred Sale of 2 units with 500,000 initial deposit
        mockMvc.perform(post("/sales/add").session(session)
                        .param("inventoryId", tire.getId().toString())
                        .param("customerName", "Nile Safari Ltd")
                        .param("customerType", "ORGANIZATION")
                        .param("quantitySold", "2")
                        .param("paymentType", "DEFERRED")
                        .param("amountPaid", "500000"))
                .andExpect(status().is3xxRedirection())
                .andExpect(flash().attributeExists("success"));

        assertThat(inventoryRepo.findById(tire.getId()).orElseThrow().getQuantity()).isEqualTo(3);

        Sale savedSale = saleRepo.findAll().getFirst();
        assertThat(savedSale.getTotalAmount()).isEqualByComparingTo("1100000");
        assertThat(savedSale.getProfit()).isEqualByComparingTo("300000");
        assertThat(savedSale.getBalanceDue()).isEqualByComparingTo("600000");
        assertThat(savedSale.getPaymentStatus()).isEqualTo("PARTIAL");

        // Settle remaining balance
        mockMvc.perform(post("/sales/pay/" + savedSale.getId()).session(session)
                        .param("paymentAmount", "600000"))
                .andExpect(status().is3xxRedirection())
                .andExpect(flash().attributeExists("success"));

        Sale settled = saleRepo.findById(savedSale.getId()).orElseThrow();
        assertThat(settled.getBalanceDue()).isEqualByComparingTo("0");
        assertThat(settled.getPaymentStatus()).isEqualTo("PAID");
    }

    @Test
    void shouldValidateDtoAndEditStockItem() throws Exception {
        MockHttpSession session = loggedInSession();

        // Invalid DTO (blank itemName, negative quantity) returns inventory view with BindingResult errors
        mockMvc.perform(post("/inventory/add").session(session)
                        .param("itemName", "")
                        .param("category", "NEW_TIRE")
                        .param("vehicleSize", "265/65 R17")
                        .param("originCountry", "Italy")
                        .param("quantity", "-2")
                        .param("unitCost", "0")
                        .param("resalePrice", "500000")
                        .param("arrivalDate", LocalDate.now().toString()))
                .andExpect(status().isOk())
                .andExpect(view().name("inventory/index"))
                .andExpect(model().attributeHasFieldErrors("inventoryDto", "itemName", "quantity", "unitCost"));

        // Create valid item, then open Edit form and Update it
        Inventory tire = inventoryRepo.save(new Inventory(
                "Original Tire", "NEW_TIRE", "225/65 R17", "Germany",
                8, new BigDecimal("400000"), new BigDecimal("540000"), LocalDate.now()));

        mockMvc.perform(get("/inventory/edit/" + tire.getId()).session(session))
                .andExpect(status().isOk())
                .andExpect(view().name("inventory/edit"));

        mockMvc.perform(post("/inventory/edit/" + tire.getId()).session(session)
                        .param("itemName", "Updated Continental Tire")
                        .param("category", "NEW_TIRE")
                        .param("vehicleSize", "225/65 R17 (RAV4)")
                        .param("originCountry", "Germany")
                        .param("quantity", "12")
                        .param("unitCost", "410000")
                        .param("resalePrice", "580000")
                        .param("arrivalDate", LocalDate.now().toString()))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/inventory"))
                .andExpect(flash().attributeExists("success"));

        Inventory updated = inventoryRepo.findById(tire.getId()).orElseThrow();
        assertThat(updated.getItemName()).isEqualTo("Updated Continental Tire");
        assertThat(updated.getQuantity()).isEqualTo(12);
        assertThat(updated.getResalePrice()).isEqualByComparingTo("580000");
    }

    @Test
    void shouldLogAndSettleTireClinicService() throws Exception {
        MockHttpSession session = loggedInSession();

        // Invalid TireClinicDto (blank motoristName & vehicleReg) returns clinic view with BindingResult errors
        mockMvc.perform(post("/clinic/add").session(session)
                        .param("motoristName", "")
                        .param("vehicleReg", "")
                        .param("damageDescription", "Nail puncture")
                        .param("serviceDone", "Mushroom plug")
                        .param("serviceFee", "0")
                        .param("paymentStatus", "PAID"))
                .andExpect(status().isOk())
                .andExpect(view().name("clinic/index"))
                .andExpect(model().attributeHasFieldErrors("clinicDto", "motoristName", "vehicleReg", "serviceFee"));

        mockMvc.perform(post("/clinic/add").session(session)
                        .param("motoristName", "Mukasa Ronald")
                        .param("motoristPhone", "+256 772 000111")
                        .param("vehicleReg", "UBG 482K")
                        .param("damageDescription", "Nail puncture")
                        .param("serviceDone", "Mushroom plug")
                        .param("serviceFee", "45000")
                        .param("paymentStatus", "DEFERRED"))
                .andExpect(status().is3xxRedirection());

        Long logId = clinicRepo.findAll().getFirst().getId();
        assertThat(clinicRepo.findById(logId).orElseThrow().getPaymentStatus()).isEqualTo("DEFERRED");

        mockMvc.perform(post("/clinic/pay/" + logId).session(session))
                .andExpect(status().is3xxRedirection());
        assertThat(clinicRepo.findById(logId).orElseThrow().getPaymentStatus()).isEqualTo("PAID");
    }
}
