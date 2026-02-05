package com.inventario.sistemaDeInventario.Inventory.Repository;

import com.inventario.sistemaDeInventario.Inventory.Model.Inventory;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface InventoryRepository extends JpaRepository<Inventory, Long> {
    List<Inventory> findByOwnerIdAndNameStartingWith(Long ownerId, String inventoryName);
    Optional<Inventory> findByOwnerIdAndName(Long ownerId, String inventoryName);
    Optional<Inventory> findByIdAndOwnerId(Long ownerId, Long inventoryId);
    boolean existsByOwnerIdAndName(Long userId, String inventoryName);
    int countByOwnerId(Long userId);
    Optional<Inventory> findByName(String name);
}

