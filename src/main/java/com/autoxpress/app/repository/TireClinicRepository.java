package com.autoxpress.app.repository;

import com.autoxpress.app.model.TireClinic;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import java.math.BigDecimal;
import java.util.List;

public interface TireClinicRepository extends JpaRepository<TireClinic, Long> {

    List<TireClinic> findAllByOrderByServiceDateDescIdDesc();

    @Query("SELECT COALESCE(SUM(t.serviceFee), 0) FROM TireClinic t")
    BigDecimal sumTotalClinicRevenue();
}
