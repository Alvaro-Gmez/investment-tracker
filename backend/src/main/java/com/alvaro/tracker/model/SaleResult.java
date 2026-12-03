package com.alvaro.tracker.model;

import java.math.BigDecimal;
import java.time.LocalDate;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

@Entity 
@Table(name = "sale_results")
public class SaleResult {
   @Id 
   @GeneratedValue (strategy = GenerationType.IDENTITY)
   private Long id;

   @Column (nullable = false)
   private String ticker;

   @Column (nullable = false)
   private LocalDate date;
   
   @Column (nullable = false, precision = 19, scale = 6)
   private BigDecimal quantity;

   @Column (nullable = false, precision = 19, scale = 4)
   private BigDecimal result;

   protected SaleResult() {

   }

   public SaleResult(String ticker, LocalDate date, BigDecimal quantity, BigDecimal result) {
      this.ticker = ticker;
      this.date = date;
      this.quantity = quantity;
      this.result = result;
   }

   public Long getId() {
      return id;
   }

   public String getTicker() {
      return ticker;
   }

   public LocalDate getDate() {
      return date;
   }

   public BigDecimal getQuantity() {
      return quantity;
   }

   public BigDecimal getResult() {
      return result;
   }
}
