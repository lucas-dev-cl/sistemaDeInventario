package com.inventario.sistemaDeInventario.Inventory.Controller;

import com.inventario.sistemaDeInventario.Inventory.DTO.Request.ItemStackDTO;
import com.inventario.sistemaDeInventario.Inventory.DTO.Response.InventorySlotResponse;
import com.inventario.sistemaDeInventario.Inventory.DTO.Response.MessageResponse;
import com.inventario.sistemaDeInventario.Inventory.Service.ItemStackService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/stack")
@RequiredArgsConstructor
public class ItemStackController {

    private final ItemStackService service;

    @PostMapping("/create")
    public ResponseEntity<MessageResponse> createItemStack(@RequestBody ItemStackDTO dto, @AuthenticationPrincipal UserDetails userDetails){
        return ResponseEntity.status(HttpStatus.CREATED).body(service.createItemStack(dto, userDetails));
    }

    @DeleteMapping("/del/{inventoryId}/{stackId}")
    public ResponseEntity<String> removeItem(@AuthenticationPrincipal UserDetails userDetails, @PathVariable Long inventoryId, @PathVariable Long stackId){
        service.removeItemFromInventory(userDetails, inventoryId, stackId);
        return ResponseEntity.noContent().build();
    }

    @DeleteMapping("/empty/{inventoryId}/{inventorySlotId}")
    public ResponseEntity<String> emptySlot(@AuthenticationPrincipal UserDetails userDetails, @PathVariable Long inventoryId, @PathVariable Long inventorySlotId){
        service.emptySlot(userDetails, inventoryId, inventorySlotId);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/{inventoryId}")
    public ResponseEntity<Page<InventorySlotResponse>> getSlots(@AuthenticationPrincipal UserDetails userDetails, @PathVariable Long inventoryId, Pageable pageable){
        return ResponseEntity.ok(service.getSlots(userDetails, inventoryId, pageable));
    }

}
