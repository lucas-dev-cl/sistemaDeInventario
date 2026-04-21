package com.inventario.sistemaDeInventario.Inventory.Controller;

import com.inventario.sistemaDeInventario.Export.Factory.ExportResolver;
import com.inventario.sistemaDeInventario.Export.Factory.GenerateExport;
import com.inventario.sistemaDeInventario.Inventory.DTO.Request.ItemStackDTO;
import com.inventario.sistemaDeInventario.Inventory.DTO.Response.InventorySlotResponse;
import com.inventario.sistemaDeInventario.Inventory.DTO.Response.MessageResponse;
import com.inventario.sistemaDeInventario.Inventory.Model.ItemStack;
import com.inventario.sistemaDeInventario.Inventory.Service.ItemStackService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/stack")
@RequiredArgsConstructor
@Tag(name = "ItemStack", description = "Operaciones administrativas del itemStack")
public class ItemStackController {

    private final ItemStackService service;
    private final ExportResolver resolver;

    @Operation(
            summary = "Crea stack de item"
    )
    @ApiResponses({
            @ApiResponse(responseCode = "201", description = "El itemStack fue creado correctamente"),
            @ApiResponse(responseCode = "400", description = "Datos inválidos"),
            @ApiResponse(responseCode = "401", description = "Usuario no autenticado"),
            @ApiResponse(responseCode = "404", description = "Inventario o item no encontrado"),
            @ApiResponse(responseCode = "409", description = "Nombre de inventario ya existente o limite de inventarios excedido")
    })
    @PostMapping("/")
    public ResponseEntity<MessageResponse> createItemStack(@Valid @RequestBody ItemStackDTO dto, @AuthenticationPrincipal UserDetails userDetails){
        return ResponseEntity.status(HttpStatus.CREATED).body(service.createItemStack(dto, userDetails));
    }

    @Operation(
            summary = "Eliminamos itemStack del inventario"
    )
    @ApiResponses({
            @ApiResponse(responseCode = "204", description = "El itemStack fue eliminado correctamente"),
            @ApiResponse(responseCode = "401", description = "Usuario no autenticado"),
            @ApiResponse(responseCode = "403", description = "Acceso denegado"),
            @ApiResponse(responseCode = "404", description = "Inventario o item no encontrado")
    })
    @DeleteMapping("/{inventoryId}/{stackId}")
    public ResponseEntity<Void> removeItem(@AuthenticationPrincipal UserDetails userDetails, @PathVariable Long inventoryId, @PathVariable Long stackId){
        service.removeItemFromInventory(userDetails, inventoryId, stackId);
        return ResponseEntity.noContent().build();
    }

    @Operation(
            summary = "Vaciamos itemStack del inventario"
    )
    @ApiResponses({
            @ApiResponse(responseCode = "204", description = "El itemStack fue vaciado correctamente"),
            @ApiResponse(responseCode = "401", description = "Usuario no autenticado"),
            @ApiResponse(responseCode = "404", description = "Inventario o slot de inventario no encontrado"),
            @ApiResponse(responseCode = "409", description = "Dato invalido")
    })
    @DeleteMapping("/empty/{inventoryId}/{inventorySlotId}")
    public ResponseEntity<String> emptySlot(@AuthenticationPrincipal UserDetails userDetails, @PathVariable Long inventoryId, @PathVariable Long inventorySlotId){
        service.emptySlot(userDetails, inventoryId, inventorySlotId);
        return ResponseEntity.noContent().build();
    }

    @Operation(
            summary = "Conseguir slots del inventario"
    )
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Slots obtenidos correctamente"),
            @ApiResponse(responseCode = "401", description = "Usuario no autenticado"),
            @ApiResponse(responseCode = "404", description = "Inventario no encontrado")
    })
    @GetMapping("/{inventoryId}")
    public ResponseEntity<Page<InventorySlotResponse>> getSlots(@AuthenticationPrincipal UserDetails userDetails, @PathVariable Long inventoryId, Pageable pageable){
        return ResponseEntity.ok(service.getSlots(userDetails, inventoryId, pageable));
    }

    @Operation(
            summary = "Exportar inventario",
            description = "Descarga los itemStacks del inventario en el formato solicitado (excel, pdf, csv, etc.)"
    )
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Archivo generado correctamente"),
            @ApiResponse(responseCode = "400", description = "Tipo de exportación inválido"),
            @ApiResponse(responseCode = "401", description = "Usuario no autenticado"),
            @ApiResponse(responseCode = "404", description = "Inventario no encontrado o no pertenece al usuario")
    })
    @GetMapping("/{inventoryId}/export")
    public ResponseEntity<byte[]> export(
            @RequestParam(defaultValue = "excel") String type,
            @AuthenticationPrincipal UserDetails userDetails,
            @PathVariable Long inventoryId){

        // Agregamos implementacion
        GenerateExport generateExport = resolver.getExport(type);

        // Si es null entonces lanzamos 400
        if(generateExport == null){
            return ResponseEntity.badRequest().build();
        }

        // Extraemos los datos
        List<ItemStack> data = service.getAllItemStacks(userDetails, inventoryId);

        // Exportamos los datos ya teniendo una implementacion elegida
        byte[] file = generateExport.export(data);

        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=\"export.xlsx\"") // Disposition atatchment "para descargar"
                .contentType(MediaType.APPLICATION_OCTET_STREAM) // Datos binarios genericos
                .body(file);
    }
}
