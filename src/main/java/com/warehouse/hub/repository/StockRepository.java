package com.warehouse.hub.repository;

import com.warehouse.hub.model.Stock;
import org.springframework.data.jpa.repository.JpaRepository;

public interface StockRepository extends JpaRepository<Stock, String> {
}
