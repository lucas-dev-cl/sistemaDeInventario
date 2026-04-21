package com.inventario.sistemaDeInventario.Inventory.Controller;

import com.inventario.sistemaDeInventario.Inventory.DTO.Request.InventoryDTO;
import com.inventario.sistemaDeInventario.Inventory.DTO.Response.InventoryResponse;
import com.inventario.sistemaDeInventario.Inventory.DTO.Response.MessageResponse;
import com.inventario.sistemaDeInventario.Inventory.Service.InventoryService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/inventory")
@RequiredArgsConstructor
@Tag(name = "Inventory", description = "Operaciones para el inventario")
public class InventoryController {

    private final InventoryService service;

    @Operation(
            summary = "Crea inventario",
            description = "Crea un inventario con los datos del DTO"
    )
    @ApiResponses({
            @ApiResponse(responseCode = "201", description = "El inventario fue creado correctamente"),
            @ApiResponse(responseCode = "400", description = "Datos inválidos"),
            @ApiResponse(responseCode = "401", description = "Usuario no autenticado"),
            @ApiResponse(responseCode = "409", description = "Nombre de inventario ya existente o limite de inventarios excedido")
    })
    @PostMapping("/")
    public ResponseEntity<MessageResponse> createInventory(@Valid @RequestBody InventoryDTO dto, @AuthenticationPrincipal UserDetails userDetails){
        return ResponseEntity.status(HttpStatus.CREATED).body(service.createInventory(dto, userDetails));
    }

    @Operation(
            summary = "Obtener inventarios",
            description = "Obtenemos inventarios del usuario"
    )
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Inventarios del usuario obtenidos correctamente"),
            @ApiResponse(responseCode = "401", description = "Usuario no autenticado")
    })
    @GetMapping("/")
    public ResponseEntity<List<InventoryResponse>> userInventories(@AuthenticationPrincipal UserDetails userDetails){
        return ResponseEntity.ok(service.getUserInventories(userDetails));
    }

    @Operation(
            summary = "Obtener inventario por nombre"
    )
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Inventarios del usuario obtenidos correctamente"),
            @ApiResponse(responseCode = "401", description = "Usuario no autenticado")
    })
    @GetMapping("/search")
    public ResponseEntity<List<InventoryResponse>> userInventoriesByName(@AuthenticationPrincipal UserDetails userDetails, @RequestParam String name){
        return ResponseEntity.ok(service.getInventoryByName(name, userDetails));
    }

    @Operation(
            summary = "Eliminamos inventario por Id"
    )
    @ApiResponses({
            @ApiResponse(responseCode = "204", description = "El inventario ha sido eliminado correctamente"),
            @ApiResponse(responseCode = "401", description = "Usuario no autenticado"),
            @ApiResponse(responseCode = "404", description = "Inventario no encontrado"),
    })
    @DeleteMapping("/{inventoryId}")
    public ResponseEntity<Void> delInventory(@AuthenticationPrincipal UserDetails userDetails, @PathVariable Long inventoryId){
        service.deleteInventory(userDetails, inventoryId);
        return ResponseEntity.noContent().build();
    }

    @Operation(
            summary = "Actualizamos inventario por Id"
    )
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "El inventario ha sido actualizado correctamente"),
            @ApiResponse(responseCode = "400", description = "Datos inválidos"),
            @ApiResponse(responseCode = "401", description = "Usuario no autenticado"),
            @ApiResponse(responseCode = "404", description = "Inventario no encontrado"),
    })
    @PatchMapping("/{inventoryId}")
    public ResponseEntity<MessageResponse> editInventory(@AuthenticationPrincipal UserDetails userDetails, @Valid @RequestBody InventoryDTO dto, @PathVariable Long inventoryId){
        return ResponseEntity.ok(service.editUserInventory(userDetails, dto, inventoryId));
    }

}
