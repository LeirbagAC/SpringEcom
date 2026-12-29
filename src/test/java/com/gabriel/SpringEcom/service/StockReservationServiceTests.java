package com.gabriel.SpringEcom.service;

import com.gabriel.SpringEcom.exceptions.FaultInjectedException;
import com.gabriel.SpringEcom.exceptions.GlobalExceptionHandler;
import com.gabriel.SpringEcom.model.Product;
import com.gabriel.SpringEcom.repo.ProductRepo;
import jakarta.persistence.EntityManager;
import org.junit.jupiter.api.Test;
import org.springframework.mock.web.MockHttpServletRequest;

import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class StockReservationServiceTests {

    @Test
    void delayIsAppliedBeforeAttemptingReservation() {
        ProductRepo productRepo = mock(ProductRepo.class);
        when(productRepo.reserveStock(anyLong(), anyInt())).thenReturn(1);
        EntityManager entityManager = mock(EntityManager.class);
        when(entityManager.find(Product.class, 1L)).thenReturn(product(1L, 10));
        StockReservationService reservationService = new StockReservationService(
                productRepo, entityManager, injector(FaultInjector.Mode.DELAY, 120, 0.0, 42));

        long start = System.nanoTime();
        reservationService.reserve(1L, 1);
        long elapsedMs = (System.nanoTime() - start) / 1_000_000;

        assertTrue(elapsedMs >= 120);
        verify(productRepo).reserveStock(1L, 1);
    }

    @Test
    void errorWithProbabilityOneReturnsServiceUnavailableAndDoesNotReserve() {
        ProductRepo productRepo = mock(ProductRepo.class);
        EntityManager entityManager = mock(EntityManager.class);
        when(entityManager.find(Product.class, 1L)).thenReturn(product(1L, 10));
        StockReservationService reservationService = new StockReservationService(
                productRepo, entityManager, injector(FaultInjector.Mode.ERROR, 0, 1.0, 42));

        FaultInjectedException exception = assertThrows(
                FaultInjectedException.class,
                () -> reservationService.reserve(1L, 1));
        var problem = new GlobalExceptionHandler().handleFaultInjected(exception, new MockHttpServletRequest());

        assertEquals(503, problem.getStatus());
        verifyNoInteractions(productRepo);
        verifyNoInteractions(entityManager);
    }

    @Test
    void errorSequenceIsReproducibleForSameSeedAndProbability() {
        List<Boolean> firstSequence = failureSequence(42);
        List<Boolean> secondSequence = failureSequence(42);

        assertEquals(firstSequence, secondSequence);
        assertTrue(firstSequence.contains(true));
        assertTrue(firstSequence.contains(false));
    }

    private List<Boolean> failureSequence(long seed) {
        FaultInjector injector = injector(FaultInjector.Mode.ERROR, 0, 0.3, seed);
        List<Boolean> failures = new ArrayList<>();
        for (int i = 0; i < 100; i++) {
            try {
                injector.inject();
                failures.add(false);
            } catch (FaultInjectedException ex) {
                failures.add(true);
            }
        }
        return failures;
    }

    private FaultInjector injector(FaultInjector.Mode mode, long delayMs, double probability, long seed) {
        return new FaultInjector(mode, delayMs, probability, seed);
    }

    private Product product(Long id, int stock) {
        Product product = new Product();
        product.setId(id);
        product.setName("Produto de teste");
        product.setStockQuantity(stock);
        return product;
    }
}
