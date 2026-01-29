package com.inventario.sistemaDeInventario.Inventory.Repository;

import com.inventario.sistemaDeInventario.Inventory.Model.InventorySlot;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface InventorySlotRepository extends JpaRepository<InventorySlot, Long> {

    Optional<InventorySlot> findByIdAndInventoryId(Long inventorySlotId, Long inventoryId);
    Page<InventorySlot> findByInventoryId(Long inventoryId, Pageable pageable);

}
