package com.alvaro.tracker.service;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

import org.springframework.stereotype.Component;

import com.alvaro.tracker.model.Lot;

@Component 
public class TwoMonthRule {
   public BigDecimal deferredLoss(LocalDate saleDate, BigDecimal soldQuantity, BigDecimal result, List<Lot> lots) {
      if(result.compareTo(BigDecimal.ZERO) >= 0) {
         return BigDecimal.ZERO;
      }

      // LocalDate windowStart = saleDate.minusMonths(2);
      // LocalDate windowEnd = saleDate.plusMonths(2);

      return BigDecimal.ZERO;
   }
   
}
