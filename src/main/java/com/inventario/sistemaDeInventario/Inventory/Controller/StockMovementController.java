package com.inventario.sistemaDeInventario.Inventory.Controller;

import com.inventario.sistemaDeInventario.Inventory.DTO.Request.StockMovementRequest;
import com.inventario.sistemaDeInventario.Inventory.DTO.Response.StockMovementResponse;
import com.inventario.sistemaDeInventario.Inventory.Model.MovementDirection;
import com.inventario.sistemaDeInventario.Inventory.Model.MovementType;
import com.inventario.sistemaDeInventario.Inventory.Service.StockMovementService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;

@RestController
@RequestMapping("/api/stock-movements")
@Tag(name = "Stock Movement", description = "Endpoints para la gestión de movimientos de inventario (Entradas/Salidas)")
public class StockMovementController {

    private final StockMovementService service;

    public StockMovementController(StockMovementService service) {
        this.service = service;
    }

    @Operation(summary = "Registrar una venta", description = "Resta stock del inventario seleccionado.")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Venta registrada exitosamente"),
            @ApiResponse(responseCode = "400", description = "Stock insuficiente o datos inválidos"),
            @ApiResponse(responseCode = "401", description = "No autorizado"),
            @ApiResponse(responseCode = "404", description = "Stack no encontrado")
    })
    @PostMapping("/sale")
    public ResponseEntity<StockMovementResponse> registerSale(@RequestBody @Valid StockMovementRequest request) {
        return ResponseEntity.ok(service.registerMovement(request, MovementType.SALE));
    }

    @Operation(summary = "Registrar una compra", description = "Suma stock al inventario seleccionado.")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Compra registrada exitosamente"),
            @ApiResponse(responseCode = "401", description = "No autorizado"),
            @ApiResponse(responseCode = "404", description = "Stack no encontrado")
    })
    @PostMapping("/purchase")
    public ResponseEntity<StockMovementResponse> registerPurchase(@RequestBody @Valid StockMovementRequest request) {
        return ResponseEntity.ok(service.registerMovement(request, MovementType.PURCHASE));
    }

    @Operation(summary = "Registrar merma/desperdicio", description = "Resta stock por motivos de pérdida o daño.")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Desperdicio registrado exitosamente"),
            @ApiResponse(responseCode = "400", description = "Stock insuficiente"),
            @ApiResponse(responseCode = "401", description = "No autorizado")
    })
    @PostMapping("/waste")
    public ResponseEntity<StockMovementResponse> registerWaste(@RequestBody @Valid StockMovementRequest request) {
        return ResponseEntity.ok(service.registerMovement(request, MovementType.WASTE));
    }

    @PostMapping("/adjustment/{direction}")
    public ResponseEntity<StockMovementResponse> registerAdjustment(
            @PathVariable MovementDirection direction, // IN o OUT
            @RequestBody @Valid StockMovementRequest request) {

        MovementType type = (direction == MovementDirection.IN)
                ? MovementType.ADJUSTMENT_IN
                : MovementType.ADJUSTMENT_OUT;

        return ResponseEntity.ok(service.registerMovement(request, type));
    }

    @Operation(summary = "Obtener historial de un stack", description = "Retorna una lista paginada de movimientos para un stack específico.")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Historial obtenido exitosamente"),
            @ApiResponse(responseCode = "401", description = "No autorizado"),
            @ApiResponse(responseCode = "404", description = "Stack no encontrado")
    })
    @GetMapping("/stack/{stackId}/history")
    public ResponseEntity<Page<StockMovementResponse>> getStackHistory(
            @PathVariable Long inventoryId,
            @PathVariable Long stackId,
            @PageableDefault(size = 20, sort = "timestamp", direction = Sort.Direction.DESC) Pageable pageable) {
        return ResponseEntity.ok(service.getStackHistory(stackId, pageable));
    }
}