package com.inventario.sistemaDeInventario.Inventory.Service;

import com.inventario.sistemaDeInventario.Exception.InsufficientStockException;
import com.inventario.sistemaDeInventario.Exception.StackNotFoundException;
import com.inventario.sistemaDeInventario.Inventory.DTO.Request.StockMovementRequest;
import com.inventario.sistemaDeInventario.Inventory.DTO.Response.StockMovementResponse;
import com.inventario.sistemaDeInventario.Inventory.Model.ItemStack;
import com.inventario.sistemaDeInventario.Inventory.Model.MovementDirection;
import com.inventario.sistemaDeInventario.Inventory.Model.MovementType;
import com.inventario.sistemaDeInventario.Inventory.Model.StockMovement;
import com.inventario.sistemaDeInventario.Inventory.Repository.ItemStackRepository;
import com.inventario.sistemaDeInventario.Inventory.Repository.StockMovementRepository;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;

@Service
@RequiredArgsConstructor
public class StockMovementService {

    private final ItemStackRepository itemStackRepository;
    private final StockMovementRepository stockMovementRepository;

    /**
     * Registra un movimiento de stock (entrada o salida) sobre un ItemStack.
     *
     * El comportamiento del movimiento depende del {@link MovementType} recibido,
     * el cual define internamente la dirección del movimiento (IN / OUT) y cómo
     * impacta sobre la cantidad del ItemStack.
     *
     * Flujo:
     * 1. Busca el ItemStack por ID.
     * 2. Aplica la lógica del movimiento según el tipo (aumentar o disminuir stock).
     * 3. Persiste los cambios en el ItemStack.
     * 4. Registra el movimiento en el historial (StockMovement).
     *
     * @param request datos necesarios para registrar el movimiento
     *                (stackId, quantity, description).
     * @param type tipo de movimiento a registrar (SALE, PURCHASE, WASTE, ADJUSTMENT, etc.).
     *
     * @return {@link StockMovementResponse} con la información del movimiento registrado.
     *
     * @throws StackNotFoundException si no existe un ItemStack con el ID proporcionado.
     * @throws InsufficientStockException si el movimiento es de salida (OUT) y la cantidad
     *         solicitada supera el stock disponible.
     */
    @Transactional
    public StockMovementResponse registerMovement(
            StockMovementRequest request,
            MovementType type
    ) {

        ItemStack itemStack = itemStackRepository.findById(request.getStackId())
                .orElseThrow(() -> new StackNotFoundException("id", request.getStackId()));

        Integer quantity = request.getQuantity();

        if (type.getDirection() == MovementDirection.OUT) {

            if (itemStack.getQuantity() < quantity) {
                throw new InsufficientStockException("Stock insuficiente");
            }

            itemStack.setQuantity(itemStack.getQuantity() - quantity);

        } else if (type.getDirection() == MovementDirection.IN) {

            itemStack.setQuantity(itemStack.getQuantity() + quantity);

        }

        itemStackRepository.save(itemStack);

        StockMovement movement = StockMovement.builder()
                .itemStack(itemStack)
                .quantity(quantity)
                .type(type)
                .direction(type.getDirection())
                .description(request.getDescription())
                .timestamp(LocalDateTime.now())
                .build();

        StockMovement saved = stockMovementRepository.save(movement);

        return mapToResponse(saved, itemStack);
    }

    /**
     * Obtener historial de un stack
     */
    public Page<StockMovementResponse> getStackHistory(Long stackId, Pageable pageable) {
        ItemStack stack = itemStackRepository.findById(stackId)
                .orElseThrow(() -> new StackNotFoundException("id", stackId));

        Page<StockMovement> stocks = stockMovementRepository.findByItemStackIdOrderByTimestampDesc(stackId, pageable);

        return stocks.map(stockMovement -> mapToResponse(stockMovement, stack));
    }

    /**
     * Mapear entidad a DTO
     */
    private StockMovementResponse mapToResponse(StockMovement movement, ItemStack itemStack) {
        return StockMovementResponse.builder()
                .id(movement.getId())
                .quantity(movement.getQuantity())
                .type(movement.getType().name())
                .direction(movement.getDirection().name())
                .description(movement.getDescription())
                .timestamp(movement.getTimestamp())
                .stackId(itemStack.getId())
                .stackLocation("#" + itemStack.getSlot().getSlotIndex())
                .itemName(itemStack.getItem().getName())
                .stockAfterMovement(movement.getQuantity())
                .build();
    }
}
