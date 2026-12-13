package com.autoxpress.app.repository;

import com.autoxpress.app.model.Inventory;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface InventoryRepository extends JpaRepository<Inventory, Long> {

    List<Inventory> findByItemNameContainingIgnoreCaseOrOriginCountryContainingIgnoreCaseOrderByIdDesc(
            String itemName, String originCountry);

    List<Inventory> findByQuantityLessThanEqualOrderByQuantityAsc(Integer threshold);

    List<Inventory> findAllByOrderByIdDesc();
}
