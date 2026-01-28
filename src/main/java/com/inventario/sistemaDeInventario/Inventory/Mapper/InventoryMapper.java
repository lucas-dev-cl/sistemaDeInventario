package com.inventario.sistemaDeInventario.Inventory.Mapper;

import com.inventario.sistemaDeInventario.Inventory.DTO.Response.InventoryResponse;
import com.inventario.sistemaDeInventario.Inventory.DTO.Response.InventorySlotResponse;
import com.inventario.sistemaDeInventario.Inventory.DTO.Response.ItemResponse;
import com.inventario.sistemaDeInventario.Inventory.DTO.Response.ItemStackResponse;
import com.inventario.sistemaDeInventario.Inventory.Model.Inventory;
import com.inventario.sistemaDeInventario.Inventory.Model.InventorySlot;
import com.inventario.sistemaDeInventario.Inventory.Model.Item;
import com.inventario.sistemaDeInventario.Inventory.Model.ItemStack;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
public class InventoryMapper {

    /**
     * Mapea una entidad Inventory a su DTO de respuesta.
     *
     * @param inventory entidad del dominio Inventory
     * @return InventoryResponse listo para ser serializado como JSON
     */
    public InventoryResponse mapToInventoryResponse(Inventory inventory){
        // Mapeamos cada slot del inventario a su DTO correspondiente
        // delegando la lógica al mapper de InventorySlot
        List<InventorySlotResponse> slots = inventory.getSlots().stream()
                .map(this::mapToInventorySlotResponse)
                .toList();

        return new InventoryResponse(
                inventory.getId(),
                inventory.getName(),
                inventory.getMaxSlots(),
                slots
        );
    }

    /**
     * Mapea un slot individual del inventario.
     *
     * Cada slot conoce su índice y puede contener (o no)
     * un ItemStack asociado.
     *
     * @param slot entidad InventorySlot
     * @return InventorySlotResponse
     */
    public InventorySlotResponse mapToInventorySlotResponse(InventorySlot slot){
        return new InventorySlotResponse(
                slot.getId(),
                slot.getSlotIndex(),
                mapToItemStackResponse(slot.getItemStack())
        );
    }

    /**
     * Mapea un ItemStack a su DTO de respuesta.
     *
     * Un ItemStack representa un item junto con su cantidad.
     * Si el slot está vacío, el stack puede ser null.
     *
     * @param stack entidad ItemStack (puede ser null)
     * @return ItemStackResponse o null si el slot está vacío
     */
    private ItemStackResponse mapToItemStackResponse(ItemStack stack){
        if(stack == null) return null;

        return new ItemStackResponse(
                stack.getId(),
                stack.getQuantity(),
                mapToItemResponse(stack.getItem())
        );
    }

    /**
     * Mapea una entidad Item a su DTO de respuesta.
     *
     * Contiene únicamente la información relevante
     * que debe exponerse en la API.
     *
     * @param item entidad Item
     * @return ItemResponse
     */
    public ItemResponse mapToItemResponse(Item item){
        return new ItemResponse(
                item.getId(),
                item.getName(),
                item.getDescription(),
                item.getCategory(),
                item.getPrice(),
                item.getMaxStackSize()
        );
    }
}
