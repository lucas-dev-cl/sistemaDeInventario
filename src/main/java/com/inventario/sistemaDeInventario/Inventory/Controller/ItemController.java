package com.inventario.sistemaDeInventario.Inventory.Controller;

import com.inventario.sistemaDeInventario.Inventory.DTO.Request.ItemDTO;
import com.inventario.sistemaDeInventario.Inventory.DTO.Response.ItemResponse;
import com.inventario.sistemaDeInventario.Inventory.DTO.Response.MessageResponse;
import com.inventario.sistemaDeInventario.Inventory.Service.ItemService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/item")
@RequiredArgsConstructor
@Tag(name = "Item", description = "Operaciones administrativas de item")
public class ItemController {

    private final ItemService service;

    @Operation(
            summary = "Crear item"
    )
    @ApiResponses({
            @ApiResponse(responseCode = "201", description = "El item fue creado correctamente"),
            @ApiResponse(responseCode = "400", description = "Datos inválidos"),
            @ApiResponse(responseCode = "401", description = "Usuario no autenticado"),
            @ApiResponse(responseCode = "409", description = "Item ya existente")
    })
    @PostMapping("/")
    public ResponseEntity<MessageResponse> createItem(@AuthenticationPrincipal UserDetails userDetails, @Valid @RequestBody ItemDTO dto){
        return ResponseEntity.status(HttpStatus.CREATED).body(service.createItemForUser(userDetails, dto));
    }

    @Operation(
            summary = "Conseguir items del usuario"
    )
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Los items del usuario han sido obtenidos correctamente"),
            @ApiResponse(responseCode = "401", description = "Usuario no autenticado")
    })
    @GetMapping("/")
    public ResponseEntity<Page<ItemResponse>> getUserItems(@AuthenticationPrincipal UserDetails userDetails, Pageable pageable){
        return ResponseEntity.ok(service.getUserItems(userDetails, pageable));
    }

    @Operation(
            summary = "Busca item por nombre"
    )
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Items conseguidos correctamente"),
            @ApiResponse(responseCode = "401", description = "Usuario no autenticado")
    })
    @GetMapping("/search")
    public ResponseEntity<Page<ItemResponse>> getUserItemsByName(@AuthenticationPrincipal UserDetails userDetails, @RequestParam String name, Pageable pageable){
        return ResponseEntity.ok(service.getUserItemsByName(userDetails, name, pageable));
    }

    @Operation(
            summary = "Eliminar item por id"
    )
    @ApiResponses({
            @ApiResponse(responseCode = "204", description = "Item eliminado correctamente"),
            @ApiResponse(responseCode = "401", description = "Usuario no autenticado"),
            @ApiResponse(responseCode = "404", description = "Item no encontrado")
    })
    @DeleteMapping("/{itemId}")
    public ResponseEntity<Void> deleteItem(@AuthenticationPrincipal UserDetails userDetails, @PathVariable Long itemId){
        service.deleteItem(userDetails, itemId);
        return ResponseEntity.noContent().build();
    }
}
