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
     * Registrar salida de stock (venta, uso, merma, etc.)
     */
    @Transactional
    public StockMovementResponse registerOutgoingMovement(StockMovementRequest request, MovementType type) {
        ItemStack itemStack = itemStackRepository.findById(request.getStackId())
                .orElseThrow(() -> new StackNotFoundException("id", request.getStackId()));

        // Validar stock disponible
        if(itemStack.getQuantity() < request.getQuantity()){
            throw new InsufficientStockException("Stock insuficiente");
        }

        // Descontar
        itemStack.setQuantity(itemStack.getQuantity() - request.getQuantity());
        itemStackRepository.save(itemStack);

        // Registrar movimiento
        StockMovement movement = StockMovement.builder()
                .itemStack(itemStack)
                .quantity(request.getQuantity())
                .type(type)
                .direction(MovementDirection.OUT)
                .description(request.getDescription())
                .timestamp(LocalDateTime.now())
                .build();

        StockMovement saved = stockMovementRepository.save(movement);

        return mapToResponse(saved, itemStack);
    }

    @Transactional
    public StockMovementResponse registerIncomingMovement(StockMovementRequest request, MovementType type){
        ItemStack itemStack = itemStackRepository.findById(request.getStackId())
                .orElseThrow(() -> new StackNotFoundException("id", request.getStackId()));

        // Aumentar
        itemStack.setQuantity(itemStack.getQuantity() + request.getQuantity());
        itemStackRepository.save(itemStack);

        // Registrar movimiento
        StockMovement movement = StockMovement.builder()
                .itemStack(itemStack)
                .quantity(request.getQuantity())
                .type(type)
                .direction(MovementDirection.IN)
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
