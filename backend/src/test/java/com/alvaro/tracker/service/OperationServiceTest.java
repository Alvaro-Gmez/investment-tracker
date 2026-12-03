package com.alvaro.tracker.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.mockito.ArgumentMatchers.any;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Spy;
import org.mockito.junit.jupiter.MockitoExtension;

import com.alvaro.tracker.exception.InsufficientPositionException;
import com.alvaro.tracker.model.Invested;
import com.alvaro.tracker.model.Lot;
import com.alvaro.tracker.model.Operation;
import com.alvaro.tracker.model.OperationRequest;
import com.alvaro.tracker.model.OperationType;
import com.alvaro.tracker.model.Position;
import com.alvaro.tracker.model.SaleResult;
import com.alvaro.tracker.repository.LotRepository;
import com.alvaro.tracker.repository.OperationRepository;
import com.alvaro.tracker.repository.SaleResultRepository;

@ExtendWith(MockitoExtension.class)
class OperationServiceTest {

   @Mock
   private OperationRepository operationRepository;
   
   @Mock
   private LotRepository lotRepository;

   @Mock 
   private SaleResultRepository saleResultRepository;

   @Spy // Mockito se asegura de que entre el componente real
   private FifoCalculator fifoCalculator = new FifoCalculator();

   @InjectMocks
   private OperationService operationService;

   @Test
   void getPosition_sumaComprasYRestaVentas() {
      // Arrange: El repositorio false devolverá estas 3 opciones
      when(operationRepository.findByTicker("AAPL")).thenReturn(List.of(
         new Operation("AAPL", OperationType.BUY, new BigDecimal("10"), new BigDecimal("150"), LocalDate.of(2026, 10, 1)),
         new Operation("AAPL", OperationType.BUY, new BigDecimal("5"), new BigDecimal("160"), LocalDate.of(2026, 10, 5)),
         new Operation("AAPL", OperationType.SELL, new BigDecimal("3"), new BigDecimal("170"), LocalDate.of(2026, 10, 10))
      ));

      // Act
      Position position = operationService.getPosition("aapl");

      // Assert
      assertThat(position.ticker()).isEqualTo("AAPL");
      assertThat(position.quantity()).isEqualByComparingTo("12");
   }

   @Test
   void create_ventaMayorQuePosicion_lanzaExcepcion() { 
      // Arrange: Devuelve una sola compra de 10 acciones
      when(operationRepository.findByTicker("AAPL")).thenReturn(List.of(
         new Operation("AAPL", OperationType.BUY, new BigDecimal("10"), new BigDecimal("150"), LocalDate.of(2026, 10, 1))
      ));
      OperationRequest request = new OperationRequest("AAPL", OperationType.SELL, new BigDecimal("20"), new BigDecimal("160"), LocalDate.of(2026, 10, 10));
      
      // Act + Assert
      assertThatThrownBy(() -> operationService.create(request))
         .isInstanceOf(InsufficientPositionException.class);
      verify(operationRepository, never()).save(any(Operation.class));
   }

   @Test
   void getInvested_sumaCantidadXPrecio_soloCompras() {
      // Arrange: Devuelve dos compras y una venta
      when(operationRepository.findByTicker("AAPL")).thenReturn(List.of(
         new Operation("AAPL", OperationType.BUY, new BigDecimal("10"), new BigDecimal("150"), LocalDate.of(2026, 10, 1)),
         new Operation("AAPL", OperationType.BUY, new BigDecimal("5"), new BigDecimal("160"), LocalDate.of(2026, 10, 1)),
         new Operation("AAPL", OperationType.SELL, new BigDecimal("3"), new BigDecimal("170"), LocalDate.of(2026, 10, 1))
      ));

      //Act
      Invested invested = operationService.getInvested("aapl");

      //Assert
      assertThat(invested.ticker()).isEqualTo("AAPL");
      assertThat(invested.invested()).isEqualByComparingTo("2300");
   }

   @Test
   void create_ventaValida_guardaOperacion() {
      // Arrange: Devuelve una compra de 10 AAPL y un request de venta de 5
      when(operationRepository.findByTicker("AAPL")).thenReturn(List.of(
         new Operation("AAPL", OperationType.BUY, new BigDecimal("10"), new BigDecimal("150"), LocalDate.of(2026, 10, 1))
      ));
      OperationRequest request = new OperationRequest("AAPL", OperationType.SELL, new BigDecimal("5"), new BigDecimal("160"), LocalDate.of(2026, 10, 10));

      // Act
      operationService.create(request);

      // Assert
      verify(operationRepository).save(any(Operation.class));
   }

   @Test 
   void create_compra_creaLote() {
      // Arrange 
      OperationRequest request = new OperationRequest("AAPL", OperationType.BUY, new BigDecimal("10"), new BigDecimal("150"), LocalDate.of(2026, 10, 1));

      // Act
      operationService.create(request);

      // Assert
      verify(lotRepository).save(any(Lot.class));
   }

   @Test 
   void create_venta_consumeLotesPorFifo() {
      // Arrange 
      when(operationRepository.findByTicker("AAPL")).thenReturn(List.of(
         new Operation("AAPL", OperationType.BUY, new BigDecimal("10"), new BigDecimal("100"), LocalDate.of(2026, 11, 1))
      ));
      Lot lote = new Lot("AAPL", LocalDate.of(2026, 11, 1), new BigDecimal("100"), new BigDecimal("10"));
      when(lotRepository.findByTickerOrderByDateAsc("AAPL")).thenReturn(List.of(lote));

      OperationRequest request = new OperationRequest("aapl", OperationType.SELL, new BigDecimal("4"), new BigDecimal("120"), LocalDate.of(2026, 11, 30));

      // Act
      operationService.create(request);
      

      // Assert
      assertThat(lote.getRemainingQuantity()).isEqualByComparingTo("6");
      verify(lotRepository).saveAll(List.of(lote));
      verify(saleResultRepository).save(any(SaleResult.class));
   }
}
