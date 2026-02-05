package com.inventario.sistemaDeInventario.Inventory.Controller;

import com.inventario.sistemaDeInventario.Inventory.DTO.Request.StockMovementRequest;
import com.inventario.sistemaDeInventario.Inventory.DTO.Response.StockMovementResponse;
import com.inventario.sistemaDeInventario.Inventory.Model.MovementType;
import com.inventario.sistemaDeInventario.Inventory.Service.StockMovementService;
import jakarta.validation.Valid;
import lombok.*;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/inventory/{inventoryId}/stock-movements")
@RequiredArgsConstructor
public class StockMovementController {

    private final StockMovementService service;

    @PostMapping("/sale")
    public ResponseEntity<StockMovementResponse> registerSale(@PathVariable Long inventoryId, @RequestBody @Valid StockMovementRequest request) {
        return ResponseEntity.ok(service.registerOutgoingMovement(request, MovementType.SALE));
    }

    @PostMapping("/purchase")
    public ResponseEntity<StockMovementResponse> registerPurchase(@PathVariable Long inventoryId, @RequestBody @Valid StockMovementRequest request) {
        return ResponseEntity.ok(service.registerIncomingMovement(request, MovementType.PURCHASE));
    }

    @PostMapping("/waste")
    public ResponseEntity<StockMovementResponse> registerWaste(@PathVariable Long inventoryId, @RequestBody @Valid StockMovementRequest request) {
        return ResponseEntity.ok(service.registerOutgoingMovement(request, MovementType.WASTE));
    }

    @PostMapping("/adjustment")
    public ResponseEntity<StockMovementResponse> registerAdjustment(@PathVariable Long inventoryId, @RequestBody @Valid StockMovementRequest request) {
        return ResponseEntity.ok(service.registerIncomingMovement(request, MovementType.ADJUSTMENT));
    }

    @GetMapping("/stack/{stackId}/history")
    public ResponseEntity<Page<StockMovementResponse>> getStackHistory(@PathVariable Long inventoryId, @PathVariable Long stackId, @PageableDefault(size = 20, sort = "timestamp", direction = Sort.Direction.DESC) Pageable pageable) {
        return ResponseEntity.ok(service.getStackHistory(stackId, pageable));
    }
}