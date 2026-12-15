package com.autoxpress.app.repository;

import org.springframework.data.jpa.repository.JpaRepository;

import com.autoxpress.app.model.Inventory;

public interface InventoryRepository extends JpaRepository<Inventory, Long> {

}
