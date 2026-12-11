package com.gabriel.SpringEcom.service;

import com.gabriel.SpringEcom.exceptions.InsufficientStockException;
import com.gabriel.SpringEcom.exceptions.NotFoundException;
import com.gabriel.SpringEcom.model.Product;
import com.gabriel.SpringEcom.repo.ProductRepo;
import jakarta.persistence.EntityManager;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class StockReservationService {

    private final ProductRepo productRepo;
    private final EntityManager entityManager;
    private final FaultInjector faultInjector;

    @Transactional(propagation = Propagation.MANDATORY)
    public void reserve(Long productId, int quantity) {
        faultInjector.inject();

        Product product = entityManager.find(Product.class, productId);
        if (product == null) {
            throw new NotFoundException("Produto", productId);
        }

        int updatedRows = productRepo.reserveStock(productId, quantity);
        entityManager.refresh(product);
        if (updatedRows == 0) {
            throw new InsufficientStockException(
                    product.getName(), product.getStockQuantity(), quantity);
        }
    }
}