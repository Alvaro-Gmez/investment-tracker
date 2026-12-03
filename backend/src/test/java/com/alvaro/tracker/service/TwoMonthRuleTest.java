package com.alvaro.tracker.service;


import static org.assertj.core.api.Assertions.assertThat;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

import org.junit.jupiter.api.Test;

import com.alvaro.tracker.model.Lot;

public class TwoMonthRuleTest {
   
   @Test 
   void deferredLoss_recompraDentroDeLaVentana_aplazaTodaLaPerdida () { // Caso A
      // Arrange
      Lot loteFeb = new Lot("AAPL", LocalDate.of(2026, 2, 1), new BigDecimal("100"), new BigDecimal("10"));
      loteFeb.consume(new BigDecimal("10"));
      Lot loteJun = new Lot("AAPL", LocalDate.of(2026, 6, 20), new BigDecimal("85"), new BigDecimal("10"));
      TwoMonthRule rule = new TwoMonthRule();
      
      //Act
      BigDecimal deferred = rule.deferredLoss(
         LocalDate.of(2026, 5, 20), // fecha de la venta
         new BigDecimal("10"),                        // acciones vendidas
         new BigDecimal("-200"),                     // resultado de la venta
         List.of(loteFeb, loteJun));                    // lista de lotes a revisar

      //Assert
      assertThat(deferred).isEqualByComparingTo("200");
   }
}
