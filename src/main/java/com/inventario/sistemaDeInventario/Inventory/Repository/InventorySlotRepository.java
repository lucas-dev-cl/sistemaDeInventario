package com.inventario.sistemaDeInventario.Inventory.Repository;

import com.inventario.sistemaDeInventario.Inventory.Model.InventorySlot;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface InventorySlotRepository extends JpaRepository<InventorySlot, Long> {

    Optional<InventorySlot> findByIdAndUserIdAndInventoryId(Long inventorySlotId, Long userId, Long inventoryId);
    Page<InventorySlot> findByInventoryIdAndUserId(Long inventoryId, Long UserId, Pageable pageable);

}
