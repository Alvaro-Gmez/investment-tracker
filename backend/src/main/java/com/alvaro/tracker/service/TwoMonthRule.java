package com.alvaro.tracker.service;

import java.math.BigDecimal;
import java.math.RoundingMode;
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

      // Ventana de compra
      LocalDate windowStart = saleDate.minusMonths(2);
      LocalDate windowEnd = saleDate.plusMonths(2);

      BigDecimal sharesInWindow = BigDecimal.ZERO;

      for(Lot lot : lots) {
         if(!lot.getDate().isBefore(windowStart) && !lot.getDate().isAfter(windowEnd)) {
            sharesInWindow = sharesInWindow.add(lot.getRemainingQuantity());
         }
      }

      BigDecimal homogeneous = sharesInWindow.min(soldQuantity);
      BigDecimal loss = result.negate();
      return loss.multiply(homogeneous).divide(soldQuantity, 2, RoundingMode.HALF_UP);
   }
   
}
