package com.alvaro.tracker.service;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

import org.springframework.stereotype.Component;

import com.alvaro.tracker.model.Lot;

@Component 
public class TwoMonthRule {
   public BigDecimal deferredLoss(LocalDate saleDate, BigDecimal soldQuantity, BigDecimal result, List<Lot> lots) {
      throw new UnsupportedOperationException("Por implementar");
   }
   
}
