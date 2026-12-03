package com.alvaro.tracker.repository;

import org.springframework.data.jpa.repository.JpaRepository;

import com.alvaro.tracker.model.SaleResult;

public interface SaleResultRepository extends JpaRepository<SaleResult, Long> {
   
}
