package com.inventario.sistemaDeInventario.Inventory.Service;

import com.inventario.sistemaDeInventario.Auth.Service.AuthService;
import com.inventario.sistemaDeInventario.Exception.*;
import com.inventario.sistemaDeInventario.Inventory.DTO.Request.ItemStackDTO;
import com.inventario.sistemaDeInventario.Inventory.DTO.Response.InventorySlotResponse;
import com.inventario.sistemaDeInventario.Inventory.DTO.Response.MessageResponse;
import com.inventario.sistemaDeInventario.Inventory.Mapper.InventoryMapper;
import com.inventario.sistemaDeInventario.Inventory.Model.Inventory;
import com.inventario.sistemaDeInventario.Inventory.Model.InventorySlot;
import com.inventario.sistemaDeInventario.Inventory.Model.Item;
import com.inventario.sistemaDeInventario.Inventory.Model.ItemStack;
import com.inventario.sistemaDeInventario.Inventory.Repository.InventoryRepository;
import com.inventario.sistemaDeInventario.Inventory.Repository.InventorySlotRepository;
import com.inventario.sistemaDeInventario.Inventory.Repository.ItemRepository;
import com.inventario.sistemaDeInventario.Inventory.Repository.ItemStackRepository;
import com.inventario.sistemaDeInventario.User.Model.UserEntity;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * Servicio encargado de la gestión de ItemStacks dentro de los inventarios.
 *
 * Responsabilidades principales:
 * - Crear stacks de items dentro de un inventario
 * - Validar reglas de negocio (cantidad, duplicados, espacio disponible)
 * - Eliminar stacks o vaciar slots
 * - Obtener los slots de un inventario con paginación
 *
 * Todas las operaciones están asociadas al usuario autenticado.
 */
@Service
@RequiredArgsConstructor
public class ItemStackService {

    private final InventoryRepository inventoryRepository;
    private final InventorySlotRepository inventorySlotRepository;
    private final ItemRepository itemRepository;
    private final ItemStackRepository itemStackRepository;
    private final InventoryMapper inventoryMapper;
    private final AuthService authService;

    /**
     * Crea un nuevo ItemStack dentro de un inventario del usuario autenticado.
     *
     * Flujo:
     * 1. Obtiene el usuario autenticado
     * 2. Busca el item por nombre
     * 3. Valida la cantidad solicitada según las reglas del item
     * 4. Busca el inventario del usuario
     * 5. Verifica que el item no esté ya presente en el inventario
     * 6. Busca un slot libre
     * 7. Crea y guarda el ItemStack
     *
     * @param dto datos necesarios para crear el stack
     * @param userDetails usuario autenticado
     * @return mensaje de confirmación
     */
    public MessageResponse createItemStack(ItemStackDTO dto, UserDetails userDetails){
        // Obtenemos al usuario autenticado
        UserEntity user = authService.getAuthenticatedUser(userDetails);

        // Obtenemos el item por el nombre
        Item item = itemRepository.findByName(dto.getItemName())
                .orElseThrow(() -> new ItemNotFoundException(dto.getItemName()));

        // Validamos la cantidad
        validateQuantity(item, dto.getQuantity());

        // Buscamos el inventario del usuario
        Inventory inventory = inventoryRepository.findByOwnerIdAndName(user.getId(), dto.getInventoryName())
                .orElseThrow(() -> new InventoryNotFoundException(dto.getInventoryName()));

        // Verificamos si el item ya existe
        validateItemNotAlreadyPresent(inventory, item);

        // Buscamos un slot sin ocupar
        InventorySlot freeSlot = getFreeSlot(inventory);

        // Creamos el itemStack
        ItemStack itemStack = new ItemStack();
        itemStack.setQuantity(dto.getQuantity());
        itemStack.setItem(item);
        freeSlot.setItemStack(itemStack);
        itemStack.setSlot(freeSlot);

        // Guardamos
        itemStackRepository.save(itemStack);

        return new MessageResponse("El stack del item " + itemStack.getItem().getName() + " ha sido creado");
    }

    /**
     * Elimina un ItemStack específico de un inventario del usuario autenticado.
     *
     * @param userDetails usuario autenticado
     * @param inventoryId id del inventario
     * @param stackId id del stack a eliminar
     */
    public void removeItemFromInventory(UserDetails userDetails, Long inventoryId, Long stackId) {
        // Obtenemos al usuario autenticado
        Long userId = authService.getAuthenticatedUserId(userDetails);

        // Obtenemos el ItemStack por ID
        ItemStack itemStack = itemStackRepository.findById(stackId)
                .orElseThrow(() -> new StackNotFoundException("id ", stackId));

        // Validamos que el slot del stack pertenezca al inventario especificado
        Inventory inventory = itemStack.getSlot().getInventory();
        if (!inventory.getId().equals(inventoryId)) {
            throw new StackNotInInventoryException("El stack no pertenece al inventario especificado");
        }

        // Validamos que el inventario pertenezca al usuario autenticado
        if (!inventory.getOwner().getId().equals(userId)) {
            throw new AccessDeniedException("No tenés permisos sobre este inventario");
        }

        // Eliminamos el stack (el slot quedará vacío automáticamente)
        itemStackRepository.delete(itemStack);
    }

    /**
     * Vacía un slot específico dentro de un inventario.
     *
     * @param userDetails usuario autenticado
     * @param inventoryId id del inventario
     * @param inventorySlotId id del slot
     */
    public void emptySlot(UserDetails userDetails, Long inventoryId, Long inventorySlotId){
        // Obtenemos al usuario autenticado
        Long userId = authService.getAuthenticatedUserId(userDetails);

        // Buscamos el inventario del usuario
        Inventory inventory = inventoryRepository
                .findByIdAndOwnerId(inventoryId, userId)
                .orElseThrow(() -> new InventoryNotFoundException(inventoryId));

        // Buscamos el slot dentro de ese inventario
        InventorySlot inventorySlot = inventorySlotRepository.findByIdAndInventoryId(inventorySlotId, inventory.getId())
                .orElseThrow(() -> new InventorySlotNotFoundException(inventorySlotId));

        // Verificamos si el slot está vacío
        if(inventorySlot.getItemStack() == null) throw new SlotAlreadyEmptyException(inventorySlotId);

        inventorySlot.setItemStack(null);

        inventorySlotRepository.save(inventorySlot);
    }

    /**
     * Obtiene los slots de un inventario del usuario autenticado con paginación.
     *
     * @param userDetails usuario autenticado
     * @param inventoryId id del inventario
     * @param pageable configuración de paginación
     * @return página de slots
     */
    public Page<InventorySlotResponse> getSlots(UserDetails userDetails, Long inventoryId, Pageable pageable){
        // Obtenemos al usuario autenticado
        Long userId = authService.getAuthenticatedUserId(userDetails);

        Inventory inventory = inventoryRepository.findByIdAndOwnerId(inventoryId, userId)
                .orElseThrow(() -> new InventoryNotFoundException(inventoryId));

        // Obtenemos los slots con el id del inventario y del usuario autenticado
        Page<InventorySlot> slots = inventorySlotRepository.findByInventoryId(inventory.getId(), pageable);

        return slots.map(inventoryMapper::mapToInventorySlotResponse);
    }

    /**
     * Obtiene los itemStack de un inventario del usuario autenticado.
     *
     * @param userDetails usuario autenticado
     * @param inventoryId id del inventario
     * @return lista de itemStack
     */
    public List<ItemStack> getAllItemStacks(UserDetails userDetails, Long inventoryId){
        // Obtenemos al usuario autenticado
        Long userId = authService.getAuthenticatedUserId(userDetails);

        // Buscamos inventario correspondiente
        Inventory inventory = inventoryRepository.findByIdAndOwnerId(inventoryId, userId)
                .orElseThrow(() -> new InventoryNotFoundException(inventoryId));

        // Obtenemos los itemStack de los slots del inventario
        return inventory.getSlots().stream()
                .map(InventorySlot::getItemStack)
                .toList();
    }

    // =========================
    // Métodos de negocio privados
    // =========================


    /**
     * Valida que la cantidad solicitada sea válida según el item.
     */
    private void validateQuantity(Item item, int quantity) {
        if (quantity <= 0) {
            throw new InvalidQuantityException(quantity);
        }

        if (quantity > item.getMaxStackSize()) {
            throw new StackOverflowException(item.getMaxStackSize());
        }
    }

    /**
     * Obtiene un slot libre dentro de un inventario.
     */
    private InventorySlot getFreeSlot(Inventory inventory) {
        return inventory.getSlots().stream()
                .filter(slot -> slot.getItemStack() == null)
                .findFirst()
                .orElseThrow(() -> new InventoryFullException(inventory.getId()));
    }

    /**
     * Verifica que el inventario no contenga ya el item.
     *
     * La validación se realiza por ID del item, ya que el item
     * es una entidad única reutilizable entre inventarios.
     */
    private void validateItemNotAlreadyPresent(Inventory inventory, Item item){
        boolean exists = inventory.getSlots().stream()
                .anyMatch(inventorySlot ->
                        inventorySlot.getItemStack() != null && inventorySlot.getItemStack().getItem().getId().equals(item.getId())
                );

        if(exists) throw new ItemAlreadyInInventoryException(item.getName());
    }
}
