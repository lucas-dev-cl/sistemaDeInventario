package com.inventario.sistemaDeInventario.Inventory.Controller;

import com.inventario.sistemaDeInventario.Inventory.DTO.Request.InventoryDTO;
import com.inventario.sistemaDeInventario.Inventory.DTO.Response.InventoryResponse;
import com.inventario.sistemaDeInventario.Inventory.DTO.Response.MessageResponse;
import com.inventario.sistemaDeInventario.Inventory.Service.InventoryService;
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
public class InventoryController {

    private final InventoryService service;

    @PostMapping("/create")
    public ResponseEntity<MessageResponse> createInventory(@RequestBody InventoryDTO dto, @AuthenticationPrincipal UserDetails userDetails){
        return ResponseEntity.status(HttpStatus.CREATED).body(service.createInventory(dto, userDetails));
    }

    @GetMapping("/")
    public ResponseEntity<List<InventoryResponse>> userInventories(@AuthenticationPrincipal UserDetails userDetails){
        return ResponseEntity.ok(service.getUserInventories(userDetails));
    }

    @GetMapping("/search")
    public ResponseEntity<List<InventoryResponse>> userInventories(@AuthenticationPrincipal UserDetails userDetails, @RequestParam String name){
        return ResponseEntity.ok(service.getInventoryByName(name, userDetails));
    }

    @DeleteMapping("/del/{inventoryId}")
    public ResponseEntity<String> delInventory(@PathVariable Long inventoryId){
        return ResponseEntity.noContent().build();
    }

    @PatchMapping("/edit/{inventoryId}")
    public ResponseEntity<MessageResponse> delInventory(@AuthenticationPrincipal UserDetails userDetails, @RequestBody InventoryDTO dto, @PathVariable Long inventoryId){
        return ResponseEntity.ok(service.editUserInventory(userDetails, dto, inventoryId));
    }

}
