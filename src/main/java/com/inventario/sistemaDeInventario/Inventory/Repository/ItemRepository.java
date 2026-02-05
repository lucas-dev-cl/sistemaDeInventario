package com.inventario.sistemaDeInventario.Inventory.Repository;

import com.inventario.sistemaDeInventario.Inventory.Model.Item;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface ItemRepository extends JpaRepository<Item, Long> {
    Optional<Item> findByName(String name);
    Optional<Item> findByIdAndUserId(Long itemId, Long userId);
    Page<Item> findByUserId(Long userId, Pageable pageable);
    Page<Item> findByUserIdAndNameStartsWith(Long userId, String name, Pageable pageable);
    boolean existsByUserIdAndName(Long userId, String name);
}
