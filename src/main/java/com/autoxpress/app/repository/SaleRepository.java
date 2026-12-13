package com.autoxpress.app.repository;

import com.autoxpress.app.model.Sale;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import java.math.BigDecimal;
import java.util.List;

public interface SaleRepository extends JpaRepository<Sale, Long> {

    List<Sale> findAllByOrderBySaleDateDescIdDesc();

    List<Sale> findByBalanceDueGreaterThanOrderByDueDateAsc(BigDecimal zero);

    boolean existsByInventoryId(Long inventoryId);

    @Query("SELECT COALESCE(SUM(s.amountPaid), 0) FROM Sale s WHERE s.paymentType = 'CASH'")
    BigDecimal sumCashSales();

    @Query("SELECT COALESCE(SUM(s.balanceDue), 0) FROM Sale s WHERE s.balanceDue > 0")
    BigDecimal sumDeferredBalances();

    @Query("SELECT COALESCE(SUM(s.profit), 0) FROM Sale s")
    BigDecimal sumTotalProfit();
}
