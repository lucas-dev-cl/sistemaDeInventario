package com.inventario.sistemaDeInventario.Inventory.Service;

import com.inventario.sistemaDeInventario.Auth.Service.AuthService;
import com.inventario.sistemaDeInventario.Exception.InventoryLimitExceededException;
import com.inventario.sistemaDeInventario.Exception.InventoryNameAlreadyExistsException;
import com.inventario.sistemaDeInventario.Exception.InventoryNotFoundException;
import com.inventario.sistemaDeInventario.Inventory.DTO.Request.InventoryDTO;
import com.inventario.sistemaDeInventario.Inventory.DTO.Response.InventoryResponse;
import com.inventario.sistemaDeInventario.Inventory.DTO.Response.MessageResponse;
import com.inventario.sistemaDeInventario.Inventory.Mapper.InventoryMapper;
import com.inventario.sistemaDeInventario.Inventory.Model.Inventory;
import com.inventario.sistemaDeInventario.Inventory.Model.InventorySlot;
import com.inventario.sistemaDeInventario.Inventory.Repository.InventoryRepository;
import com.inventario.sistemaDeInventario.User.Model.UserEntity;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
/**
 * Servicio encargado de la lógica de negocio relacionada con los inventarios.
 * Se encarga de crear y obtener inventarios asociados a un usuario y eliminar inventario.
 */
public class InventoryService {

    private final InventoryRepository inventoryRepository;
    private final InventoryMapper inventoryMapper;
    private final AuthService authService;

    /**
     * Crea un nuevo inventario para el usuario autenticado.
     *
     * @param dto          DTO con los datos del inventario (nombre, slots máximos).
     * @param userDetails  Usuario autenticado proveniente de Spring Security.
     * @return MessageResponse con un mensaje de confirmación.
     */
    public MessageResponse createInventory(InventoryDTO dto, UserDetails userDetails) {
        // Obtenemos al usuario autenticado
        UserEntity user = authService.getAuthenticatedUser(userDetails);

        // Validamos
        validateCanCreateInventory(user);

        // Combrobamos si el nombre de inventario ya existe
        existInventoryName(user.getId(), dto.getName());

        // Creamos el inventario
        Inventory inventory = new Inventory();
        inventory.setName(dto.getName());
        inventory.setMaxSlots(dto.getMaxSlots());
        inventory.setOwner(user);

        // Creamos los slots, seteamos a que inventario pertenece y lo añadimos a la lista
        initializeSlots(inventory);

        // Lo guardamos, al tener cascade.All, no es necesario guardar el slot explicitamente
        inventoryRepository.save(inventory);

        return new MessageResponse("El inventario para el usuario " + user.getUsername() + " ha sido creado");
    }

    /**
     * Obtiene un inventario específico del usuario autenticado por nombre.
     *
     * @param name         Nombre del inventario.
     * @param userDetails Usuario autenticado.
     * @return InventoryResponse con los datos del inventario.
     */
    public List<InventoryResponse> getInventoryByName(String name, UserDetails userDetails){
        // Obtenemos al usuario autenticado
        Long userId = authService.getAuthenticatedUserId(userDetails);

        // Buscamos el inventario que pertenezca al usuario y tenga ese nombre
        List<Inventory> inventories = inventoryRepository.findByOwnerIdAndNameStartingWith(userId, name);

        // Mapeamos la entidad a un response
        return inventories.stream()
                .map(inventoryMapper::mapToInventoryResponse)
                .toList();
    }

    /**
     * Elimina un inventario por su ID.
     *
     * @param userDetails usuario autenticado.
     * @param inventoryId ID del inventario a eliminar.
     */
    public void deleteInventory(UserDetails userDetails, Long inventoryId){
        Long userId = authService.getAuthenticatedUserId(userDetails);

        // Buscamos el inventario y el dueño por ID
        Inventory inventory = inventoryRepository.findByIdAndOwnerId(inventoryId, userId)
                .orElseThrow(() -> new InventoryNotFoundException(inventoryId));

        // Eliminamos el inventario
        inventoryRepository.delete(inventory);
    }

    /**
     * Obtiene todos los inventarios del usuario autenticado.
     *
     * @param userDetails Usuario autenticado.
     * @return Lista de inventarios mapeados a InventoryResponse.
     */
    public List<InventoryResponse> getUserInventories(UserDetails userDetails){
        // Obtenemos al usuario autenticado
        UserEntity user = authService.getAuthenticatedUser(userDetails);

        // Convertimos la lista de entidades a responses
        return user.getUserInventories().stream()
                .map(inventoryMapper::mapToInventoryResponse)
                .toList();
    }

    /**
     * Actualiza los datos de un inventario perteneciente al usuario autenticado.
     *
     * <p>El inventario se busca utilizando su identificador y el ID del usuario,
     * garantizando que solo el propietario pueda modificarlo.
     * Si el inventario no existe o no pertenece al usuario, se lanza una excepción.</p>
     *
     * <p>Una vez validada la propiedad, se actualizan los campos editables
     * del inventario y se persisten los cambios.</p>
     *
     * @param userDetails detalles del usuario autenticado
     * @param dto objeto con los nuevos datos del inventario
     * @param inventoryId identificador del inventario a editar
     * @return mensaje de confirmación de la actualización
     * @throws InventoryNotFoundException si el inventario no existe
     *         o no pertenece al usuario autenticado
     */
    public MessageResponse editUserInventory(UserDetails userDetails, InventoryDTO dto, Long inventoryId){
        Long userId = authService.getAuthenticatedUserId(userDetails);

        Inventory inventory = inventoryRepository.findByIdAndOwnerId(inventoryId, userId)
                .orElseThrow(() -> new InventoryNotFoundException(inventoryId));

        inventory.setName(dto.getName());
        inventory.setMaxSlots(dto.getMaxSlots());

        inventoryRepository.save(inventory);

        return new MessageResponse("El inventario ha sido actualizado");
    }

    // =========================
    // Métodos de negocio privados
    // =========================

    /**
     * Inicializa los slots del inventario según la cantidad máxima permitida.
     * Cada slot se crea vacío y asociado al inventario.
     *
     * @param inventory Inventario al que pertenecen los slots.
     */
    private void initializeSlots(Inventory inventory) {
        for (int i = 0; i < inventory.getMaxSlots(); i++) {
            InventorySlot slot = new InventorySlot();
            slot.setInventory(inventory);
            slot.setSlotIndex(i);
            inventory.getSlots().add(slot);
        }
    }

    /**
     * Verifica que el usuario no tenga un inventario con el mismo nombre.
     *
     * @param userId        ID del usuario.
     * @param inventoryName Nombre del inventario.
     * @throws InventoryNameAlreadyExistsException si el nombre ya existe para ese usuario.
     */
    private void existInventoryName(Long userId, String inventoryName){
        if(inventoryRepository.existsByOwnerIdAndName(userId, inventoryName)){
            throw new InventoryNameAlreadyExistsException(inventoryName);
        }
    }

    /**
     * Valida si el usuario puede crear un nuevo inventario según el límite
     * establecido por su plan de suscripción.
     *
     * <p>La validación se realiza antes de la creación del inventario.
     * Si la cantidad actual de inventarios del usuario es igual o superior
     * al máximo permitido por su plan, se lanza una excepción.</p>
     *
     * @param user usuario autenticado que intenta crear un inventario
     * @throws InventoryLimitExceededException si el usuario alcanzó o superó
     *         el límite de inventarios permitido por su plan
     */
    private void validateCanCreateInventory(UserEntity user) {
        int currentInventories = inventoryRepository.countByOwnerId(user.getId());

        int maxInventoriesLimit = user.getPlan().getMaxInventories();

        if(currentInventories >= maxInventoriesLimit){
            throw new InventoryLimitExceededException(
                    "Ya alcanzaste el límite de inventarios de tu plan"
            );
        }
    }
}
