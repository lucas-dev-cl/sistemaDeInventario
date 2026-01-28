package com.inventario.sistemaDeInventario.Inventory.Service;

import com.inventario.sistemaDeInventario.Auth.Service.AuthService;
import com.inventario.sistemaDeInventario.Config.Security.User.UserDetailsImpl;
import com.inventario.sistemaDeInventario.Exception.ItemAlreadyExistsException;
import com.inventario.sistemaDeInventario.Inventory.DTO.Request.ItemDTO;
import com.inventario.sistemaDeInventario.Inventory.DTO.Response.ItemResponse;
import com.inventario.sistemaDeInventario.Inventory.DTO.Response.MessageResponse;
import com.inventario.sistemaDeInventario.Inventory.Mapper.InventoryMapper;
import com.inventario.sistemaDeInventario.Inventory.Model.Item;
import com.inventario.sistemaDeInventario.Inventory.Repository.ItemRepository;
import com.inventario.sistemaDeInventario.User.Model.UserEntity;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
/**
 * Servicio encargado de la lógica de negocio relacionada con los ítems.
 * Permite crear ítems y obtener los ítems pertenecientes a un usuario.
 */
public class ItemService {

    private final ItemRepository itemRepository;
    private final InventoryMapper inventoryMapper;
    private final AuthService authService;

    /**
     * Crea un nuevo ítem para el usuario autenticado.
     *
     * @param dto         DTO con la información del ítem a crear.
     * @param userDetails Usuario autenticado proveniente de Spring Security.
     * @return MessageResponse con un mensaje de confirmación.
     */
    public MessageResponse createItemForUser(UserDetails userDetails, ItemDTO dto){
        // Obtenemos al usuario autenticado
        UserEntity user = authService.getAuthenticatedUser(userDetails);

        // Comprobamos si el item ya existe
        existItem(user, dto.getName());

        // Creamos el item
        Item item = new Item();
        item.setName(dto.getName());
        item.setDescription(dto.getDescription());
        item.setCategory(dto.getCategory());
        item.setPrice(dto.getPrice());
        item.setStackeable(dto.isStackeable());
        item.setMaxStackSize(dto.getMaxStackSize());
        item.setUser(user);

        // Guardamos el item creado
        itemRepository.save(item);

        return new MessageResponse("El item " + item.getName() + " ha sido creado");
    }

    /**
     * Obtiene todos los ítems del usuario autenticado de forma paginada.
     *
     * @param userDetails Usuario autenticado.
     * @param pageable    Información de paginación.
     * @return Página de ítems mapeados a ItemResponse.
     */
    public Page<ItemResponse> getUserItems(UserDetails userDetails, Pageable pageable){
        // Obtenemos el id usuario del autenticado
        Long userId = ((UserDetailsImpl) userDetails).getId();

        // Buscamos los ítems que pertenecen al usuario
        Page<Item> items = itemRepository.findByUserId(userId, pageable);

        // Mapeamos la página de entidades a respuestas
        return items.map(inventoryMapper::mapToItemResponse);
    }

    /**
     * Obtiene los ítems del usuario autenticado filtrados por nombre,
     * permitiendo búsquedas parciales (startsWith).
     *
     * @param userDetails Usuario autenticado.
     * @param name        Texto por el cual comienza el nombre del ítem.
     * @param pageable    Información de paginación.
     * @return Página de ítems mapeados a ItemResponse.
     */
    public Page<ItemResponse> getUserItemsByName(UserDetails userDetails, String name, Pageable pageable){
        // Obtenemos el id usuario del autenticado
        Long userId = ((UserDetailsImpl) userDetails).getId();

        // Buscamos los ítems del usuario cuyo nombre comienza con el texto dado
        Page<Item> items = itemRepository.findByUserIdAndStartsWithName(userId, name, pageable);

        // Mapeamos la página de entidades a respuestas
        return items.map(inventoryMapper::mapToItemResponse);
    }


    // =========================
    // Métodos de negocio privados
    // =========================

    private void existItem(UserEntity user, String itemName){
        if(itemRepository.existsByUserIdAndName(user.getId(), itemName)){
            throw new ItemAlreadyExistsException(itemName);
        }
    }

}
