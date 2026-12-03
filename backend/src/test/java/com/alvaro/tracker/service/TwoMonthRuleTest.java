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
      Lot loteJun = new Lot("AAPL", LocalDate.of(2026, 6, 20), new BigDecimal("85"), new BigDecimal("10"));
      loteFeb.consume(new BigDecimal("10"));
      TwoMonthRule rule = new TwoMonthRule();
      
      //Act
      BigDecimal deferred = rule.deferredLoss(
         LocalDate.of(2026, 6, 1), // fecha de la venta
         new BigDecimal("10"),                        // acciones vendidas
         new BigDecimal("-200"),                     // resultado de la venta
         List.of(loteFeb, loteJun));                    // lista de lotes a revisar

      //Assert
      assertThat(deferred).isEqualByComparingTo("200");
   }

   @Test 
   void deferredLoss_recompraFueraDeLaVentana_noAplazaNada () { // Caso B
      // Arrange
      Lot loteFeb = new Lot("AAPL", LocalDate.of(2026, 2, 1), new BigDecimal("100"), new BigDecimal("10"));
      Lot loteAgo = new Lot("AAPL", LocalDate.of(2026, 8, 15), new BigDecimal("85"), new BigDecimal("10"));
      loteFeb.consume(new BigDecimal("10"));
      TwoMonthRule rule = new TwoMonthRule();
      
      //Act
      BigDecimal deferred = rule.deferredLoss(
         LocalDate.of(2026, 6, 1), // fecha de la venta
         new BigDecimal("10"),                        // acciones vendidas
         new BigDecimal("-200"),                     // resultado de la venta
         List.of(loteFeb, loteAgo));                    // lista de lotes a revisar

      //Assert
      assertThat(deferred).isEqualByComparingTo("0");
   }

   @Test 
   void deferredLoss_ventaConGanancia_noAplazaNada () { // Caso C
      // Arrange
      Lot loteFeb = new Lot("AAPL", LocalDate.of(2026, 2, 1), new BigDecimal("100"), new BigDecimal("10"));
      Lot loteJun = new Lot("AAPL", LocalDate.of(2026, 6, 10), new BigDecimal("115"), new BigDecimal("10"));
      loteFeb.consume(new BigDecimal("10"));
      TwoMonthRule rule = new TwoMonthRule();
      
      //Act
      BigDecimal deferred = rule.deferredLoss(
         LocalDate.of(2026, 6, 1), // fecha de la venta
         new BigDecimal("10"),                       // acciones vendidas
         new BigDecimal("200"),                    // resultado de la venta
         List.of(loteFeb, loteJun));                   // lista de lotes a revisar

      //Assert
      assertThat(deferred).isEqualByComparingTo("0");
   }

   @Test 
   void deferredLoss_compraAnteriorQueSeConserva_aplazaLaParte () { // Caso D
      // Arrange
      Lot loteFeb = new Lot("AAPL", LocalDate.of(2026, 2, 1), new BigDecimal("100"), new BigDecimal("10"));
      Lot loteMay = new Lot("AAPL", LocalDate.of(2026, 5, 15), new BigDecimal("90"), new BigDecimal("5"));
      loteFeb.consume(new BigDecimal("10"));
      TwoMonthRule rule = new TwoMonthRule();
      
      //Act
      BigDecimal deferred = rule.deferredLoss(
         LocalDate.of(2026, 6, 1), // fecha de la venta
         new BigDecimal("10"),                       // acciones vendidas
         new BigDecimal("-200"),                    // resultado de la venta
         List.of(loteFeb, loteMay));                   // lista de lotes a revisar

      //Assert
      assertThat(deferred).isEqualByComparingTo("100");
   }

   @Test 
   void deferredLoss_loteVendidoDentroDeLaVentana_noAplazaNada () { // Caso E
      // Arrange
      Lot loteMay = new Lot("AAPL", LocalDate.of(2026, 5, 1), new BigDecimal("100"), new BigDecimal("10"));
      loteMay.consume(new BigDecimal("10"));
      TwoMonthRule rule = new TwoMonthRule();
      
      //Act
      BigDecimal deferred = rule.deferredLoss(
         LocalDate.of(2026, 6, 1), // fecha de la venta
         new BigDecimal("10"),                       // acciones vendidas
         new BigDecimal("-200"),                    // resultado de la venta
         List.of(loteMay));                   // lista de lotes a revisar

      //Assert
      assertThat(deferred).isEqualByComparingTo("0");
   }
}
