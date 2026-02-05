package com.inventario.sistemaDeInventario.Inventory.Controller;

import com.inventario.sistemaDeInventario.Inventory.DTO.Request.ItemDTO;
import com.inventario.sistemaDeInventario.Inventory.DTO.Response.ItemResponse;
import com.inventario.sistemaDeInventario.Inventory.DTO.Response.MessageResponse;
import com.inventario.sistemaDeInventario.Inventory.Service.ItemService;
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
public class ItemController {

    private final ItemService service;

    @PostMapping("/create")
    public ResponseEntity<MessageResponse> createItem(@AuthenticationPrincipal UserDetails userDetails, @RequestBody ItemDTO dto){
        return ResponseEntity.status(HttpStatus.CREATED).body(service.createItemForUser(userDetails, dto));
    }

    @GetMapping("/")
    public ResponseEntity<Page<ItemResponse>> getUserItems(@AuthenticationPrincipal UserDetails userDetails, Pageable pageable){
        return ResponseEntity.ok(service.getUserItems(userDetails, pageable));
    }

    @GetMapping("/search")
    public ResponseEntity<Page<ItemResponse>> getUserItemsByName(@AuthenticationPrincipal UserDetails userDetails, @RequestParam String name, Pageable pageable){
        return ResponseEntity.ok(service.getUserItemsByName(userDetails, name, pageable));
    }

    @DeleteMapping("/del/{itemId}")
    public ResponseEntity<String> deleteItem(@AuthenticationPrincipal UserDetails userDetails, @PathVariable Long itemId){
        service.deleteItem(userDetails, itemId);
        return ResponseEntity.noContent().build();
    }

}
