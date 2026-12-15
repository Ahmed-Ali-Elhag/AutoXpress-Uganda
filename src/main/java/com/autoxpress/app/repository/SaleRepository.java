package com.autoxpress.app.repository;

import org.springframework.data.jpa.repository.JpaRepository;

import com.autoxpress.app.model.Sale;

public interface SaleRepository extends JpaRepository<Sale, Long> {

}
