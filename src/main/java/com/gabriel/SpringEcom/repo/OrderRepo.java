package com.gabriel.SpringEcom.repo;

import com.gabriel.SpringEcom.model.Order;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.UUID;

@Repository
public interface OrderRepo extends JpaRepository<Order , Long> {
    Page<Order> findAllByUserExternalId(UUID externalId, Pageable pageable);
    Page<Order> findByUserId(Long userId, Pageable pageable);
}
