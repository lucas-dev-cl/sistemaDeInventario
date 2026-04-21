package com.inventario.sistemaDeInventario.Inventory.Repository;

import com.inventario.sistemaDeInventario.Inventory.Model.ItemStack;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;


@Repository
public interface ItemStackRepository extends JpaRepository<ItemStack, Long> {
}
