package com.inventario.sistemaDeInventario.Inventory.ServiceTest;

import com.inventario.sistemaDeInventario.Auth.Service.AuthService;
import com.inventario.sistemaDeInventario.Config.Security.User.UserDetailsImpl;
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
import com.inventario.sistemaDeInventario.Inventory.Service.ItemStackService;
import com.inventario.sistemaDeInventario.User.Model.UserEntity;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;

import java.util.List;
import java.util.Optional;

import static org.mockito.Mockito.*;
import static org.junit.jupiter.api.Assertions.*;

@ExtendWith(MockitoExtension.class)
public class ItemStackServiceTest {

    @Mock
    private InventoryRepository inventoryRepository;

    @Mock
    private InventorySlotRepository inventorySlotRepository;

    @Mock
    private ItemRepository itemRepository;

    @Mock
    private ItemStackRepository itemStackRepository;

    @Mock
    private InventoryMapper inventoryMapper;

    @Mock
    private AuthService authService;

    @InjectMocks
    private ItemStackService service;

    /**
     * Happy Path: creación correcta de un ItemStack.
     *
     * El test valida que:
     * - Se obtenga correctamente el usuario autenticado.
     * - El ítem exista en la base de datos.
     * - El inventario del usuario exista.
     * - Se asigne un slot disponible dentro del inventario.
     * - Se persista correctamente el ItemStack.
     * - Se retorne el mensaje de confirmación esperado.
     */
    @Test
    void createItemStack(){
        // Arrange

        // Usuario autenticado
        UserDetailsImpl userDetails = mock(UserDetailsImpl.class);

        // DTO con la información del stack a crear
        ItemStackDTO stackDto = new ItemStackDTO();
        stackDto.setQuantity(12);
        stackDto.setItemName("producto1");
        stackDto.setInventoryName("inventario1");

        // Usuario dueño del inventario
        UserEntity user = new UserEntity();
        user.setId(12L);

        // Ítem existente y stackeable
        Item item = new Item();
        item.setId(1L);
        item.setMaxStackSize(100);

        // Slot disponible dentro del inventario
        InventorySlot slot = new InventorySlot();
        slot.setSlotIndex(1);

        // Creamos el ItemStack
        ItemStack itemStack = new ItemStack();
        itemStack.setItem(item);
        itemStack.setSlot(slot);

        // Inventario del usuario con slots inicializados
        Inventory inventory = new Inventory();
        inventory.setMaxSlots(10);
        inventory.setSlots(List.of(slot));

        // Simulamos la obtención del usuario autenticado
        when(authService.getAuthenticatedUser(userDetails))
                .thenReturn(user);

        // Simulamos la búsqueda del ítem
        when(itemRepository.findByName(stackDto.getItemName()))
                .thenReturn(Optional.of(item));

        // Simulamos la búsqueda del inventario por usuario y nombre
        when(inventoryRepository.findByOwnerIdAndName(user.getId(), stackDto.getInventoryName()))
                .thenReturn(Optional.of(inventory));

        // Act

        // Ejecutamos la creación del stack
        MessageResponse res = service.createItemStack(stackDto, userDetails);

        // Assert

        // Validamos el mensaje de respuesta
        assertEquals(
                "El stack del item " + itemStack.getItem().getName() + " ha sido creado",
                res.getMessage()
        );

        // Capturamos el ItemStack persistido
        ArgumentCaptor<ItemStack> captor = ArgumentCaptor.forClass(ItemStack.class);
        verify(itemStackRepository).save(captor.capture());

        ItemStack stackCaptured = captor.getValue();

        // Validamos el stack creado
        assertNotNull(stackCaptured);
        assertEquals(1L, stackCaptured.getItem().getId());
        assertEquals(1, stackCaptured.getSlot().getSlotIndex());
    }

    /**
     * Error Path: el ítem a stackear no existe en la base de datos.
     *
     * El test valida que:
     * - Se obtenga correctamente el usuario autenticado.
     * - No se encuentre el ítem por su nombre.
     * - Se lance la excepción ItemNotFoundException.
     * - No se intente persistir ningún ItemStack.
     */
    @Test
    void createItemStack_ItemNotFoundException(){
        // Arrange

        // Usuario autenticado
        UserDetailsImpl userDetails = mock(UserDetailsImpl.class);

        UserEntity user = new UserEntity();

        // DTO con el nombre del ítem inexistente
        ItemStackDTO stackDto = new ItemStackDTO();
        stackDto.setItemName("producto1");

        // Simulamos la obtención del usuario autenticado
        when(authService.getAuthenticatedUser(userDetails))
                .thenReturn(user);

        // Simulamos que el ítem no existe
        when(itemRepository.findByName(stackDto.getItemName()))
                .thenReturn(Optional.empty());

        // Act + Assert

        // Se espera la excepción cuando el ítem no es encontrado
        assertThrows(
                ItemNotFoundException.class,
                () -> service.createItemStack(stackDto, userDetails)
        );

        // Verificamos que nunca se haya intentado guardar el stack
        verify(itemStackRepository, never()).save(any(ItemStack.class));
    }

    /**
     * Error Path: el inventario no existe para el usuario autenticado.
     *
     * El test valida que:
     * - El usuario autenticado se obtenga correctamente.
     * - El ítem exista en la base de datos.
     * - El inventario solicitado no sea encontrado.
     * - Se lance la excepción InventoryNotFoundException.
     * - No se persista ningún ItemStack.
     */
    @Test
    void createItemStack_InventoryNotFoundException(){
        // Arrange

        // Usuario autenticado
        UserDetailsImpl userDetails = mock(UserDetailsImpl.class);

        UserEntity user = new UserEntity();

        // DTO con la información del stack
        ItemStackDTO stackDto = new ItemStackDTO();
        stackDto.setItemName("producto1");
        stackDto.setInventoryName("inventario1");
        stackDto.setQuantity(20);

        // Ítem existente con stack permitido
        Item item = new Item();
        item.setMaxStackSize(30);

        // Simulamos la obtención del usuario autenticado
        when(authService.getAuthenticatedUser(userDetails))
                .thenReturn(user);

        // Simulamos la búsqueda exitosa del ítem
        when(itemRepository.findByName(stackDto.getItemName()))
                .thenReturn(Optional.of(item));

        // Simulamos que el inventario no existe para el usuario
        when(inventoryRepository.findByOwnerIdAndName(user.getId(), stackDto.getInventoryName()))
                .thenReturn(Optional.empty());

        // Act + Assert

        // Se espera la excepción cuando el inventario no es encontrado
        assertThrows(
                InventoryNotFoundException.class,
                () -> service.createItemStack(stackDto, userDetails)
        );

        // Verificamos que nunca se haya intentado guardar el stack
        verify(itemStackRepository, never()).save(any(ItemStack.class));
    }

    /**
     * Error Path: la cantidad del stack es inválida.
     *
     * El test valida que:
     * - Se obtenga correctamente el usuario autenticado.
     * - El ítem exista en la base de datos.
     * - La cantidad solicitada sea inválida (menor o igual a cero).
     * - Se lance la excepción InvalidQuantityException.
     * - No se persista ningún ItemStack.
     */
    @Test
    void createItemStack_InvalidQuantityException(){
        // Arrange

        // Usuario autenticado
        UserDetailsImpl userDetails = mock(UserDetailsImpl.class);

        UserEntity user = new UserEntity();

        // DTO con cantidad inválida
        ItemStackDTO stackDto = new ItemStackDTO();
        stackDto.setItemName("producto1");
        stackDto.setInventoryName("inventario1");
        stackDto.setQuantity(-10);

        // Ítem existente
        Item item = new Item();
        item.setMaxStackSize(10);

        // Simulamos la obtención del usuario autenticado
        when(authService.getAuthenticatedUser(userDetails))
                .thenReturn(user);

        // Simulamos la búsqueda exitosa del ítem
        when(itemRepository.findByName(stackDto.getItemName()))
                .thenReturn(Optional.of(item));

        // Act + Assert

        // Se espera la excepción por cantidad inválida
        assertThrows(
                InvalidQuantityException.class,
                () -> service.createItemStack(stackDto, userDetails)
        );

        // Verificamos que nunca se haya intentado guardar el stack
        verify(itemStackRepository, never()).save(any(ItemStack.class));
    }

    /**
     * Error Path: la cantidad solicitada supera el tamaño máximo del stack.
     *
     * El test valida que:
     * - Se obtenga correctamente el usuario autenticado.
     * - El ítem exista en la base de datos.
     * - La cantidad solicitada sea mayor al maxStackSize del ítem.
     * - Se lance la excepción StackOverflowException.
     * - No se persista ningún ItemStack.
     */
    @Test
    void createItemStack_StackOverflowException(){
        // Arrange

        // Usuario autenticado
        UserDetailsImpl userDetails = mock(UserDetailsImpl.class);

        UserEntity user = new UserEntity();

        // DTO con cantidad mayor al máximo permitido
        ItemStackDTO stackDto = new ItemStackDTO();
        stackDto.setItemName("producto1");
        stackDto.setInventoryName("inventario1");
        stackDto.setQuantity(20);

        // Ítem con stack máximo menor a la cantidad solicitada
        Item item = new Item();
        item.setMaxStackSize(10);

        // Simulamos la obtención del usuario autenticado
        when(authService.getAuthenticatedUser(userDetails))
                .thenReturn(user);

        // Simulamos la búsqueda exitosa del ítem
        when(itemRepository.findByName(stackDto.getItemName()))
                .thenReturn(Optional.of(item));

        // Act + Assert

        // Se espera la excepción por superar el tamaño máximo del stack
        assertThrows(
                StackOverflowException.class,
                () -> service.createItemStack(stackDto, userDetails)
        );

        // Verificamos que nunca se haya intentado guardar el stack
        verify(itemStackRepository, never()).save(any(ItemStack.class));
    }

    /**
     * Happy Path: eliminación de un ItemStack de un inventario.
     *
     * El test valida que:
     * - Se obtenga correctamente el ID del usuario autenticado.
     * - Se encuentre el ItemStack asociado al usuario y al inventario.
     * - Se invoque el método delete del repositorio.
     */
    @Test
    void removeItemFromInventory(){
        // Arrange

        // Usuario autenticado
        UserDetailsImpl userDetails = mock(UserDetailsImpl.class);

        UserEntity user = new UserEntity();
        user.setId(77L);

        // Creamos un inventario valido
        Inventory inventory = new Inventory();
        inventory.setId(2L);
        inventory.setOwner(user);
        user.setUserInventories(List.of(inventory));

        // Creamos un slot valido para el stack
        InventorySlot slot = new InventorySlot();
        slot.setInventory(inventory);
        inventory.setSlots(List.of(slot));

        // Stack existente dentro del inventario
        ItemStack itemStack = new ItemStack();
        itemStack.setId(1L);
        itemStack.setSlot(slot);

        // Simulamos la obtención del ID del usuario autenticado
        when(authService.getAuthenticatedUserId(userDetails))
                .thenReturn(77L);

        // Simulamos la búsqueda del stack por usuario e inventario
        when(itemStackRepository.findById(itemStack.getId()))
                .thenReturn(Optional.of(itemStack));

        // Act

        // Ejecutamos la eliminación del stack
        service.removeItemFromInventory(userDetails, 2L, itemStack.getId());

        // Assert

        // Verificamos que el stack haya sido eliminado
        verify(itemStackRepository).delete(any(ItemStack.class));
    }

    /**
     * Error Path: el ItemStack no existe para el usuario y el inventario indicados.
     *
     * El test valida que:
     * - Se obtenga correctamente el ID del usuario autenticado.
     * - No se encuentre el ItemStack por su ID, usuario e inventario.
     * - Se lance la excepción ItemNotFoundException.
     * - No se intente eliminar ningún ItemStack.
     */
    @Test
    void removeItemFromInventory_StackNotFoundException(){
        // Arrange

        // Usuario autenticado
        UserDetailsImpl userDetails = mock(UserDetailsImpl.class);

        // ID del stack a eliminar
        ItemStack itemStack = new ItemStack();
        itemStack.setId(1L);

        // Simulamos la obtención del ID del usuario autenticado
        when(authService.getAuthenticatedUserId(userDetails))
                .thenReturn(77L);

        // Simulamos que el stack no existe para ese usuario
        when(itemStackRepository.findById(itemStack.getId()))
                .thenReturn(Optional.empty());

        // Act + Assert

        // Se espera la excepción cuando el stack no es encontrado
        assertThrows(
                StackNotFoundException.class,
                () -> service.removeItemFromInventory(userDetails, 2L, itemStack.getId())
        );

        // Verificamos que nunca se haya intentado eliminar el stack
        verify(itemStackRepository, never()).delete(any(ItemStack.class));
    }

    /**
     * Happy Path: vaciar un slot del inventario.
     *
     * El test valida que:
     * - Se obtenga correctamente el ID del usuario autenticado.
     * - Se encuentre el slot dentro del inventario del usuario.
     * - El slot tenga un ItemStack asignado previamente.
     * - El ItemStack sea removido del slot.
     * - Se persista el slot actualizado.
     */
    @Test
    void emptySlotTest(){
        // Arrange

        // Usuario autenticado
        UserDetailsImpl userDetails = mock(UserDetailsImpl.class);

        // Inventario del usuario
        Inventory inventory = new Inventory();
        inventory.setId(12L);

        // Stack presente en el slot
        ItemStack itemStack = new ItemStack();

        // Slot con un ItemStack asignado
        InventorySlot slot = new InventorySlot();
        slot.setId(1L);
        slot.setItemStack(itemStack);

        // Simulamos la obtención del ID del usuario autenticado
        when(authService.getAuthenticatedUserId(userDetails))
                .thenReturn(77L);

        // Simulamos la obtención del inventario del usuario
        when(inventoryRepository.findByIdAndOwnerId(inventory.getId(), 77L))
                .thenReturn(Optional.of(inventory));

        // Simulamos la búsqueda del slot por usuario e inventario
        when(inventorySlotRepository.findByIdAndInventoryId(
                slot.getId(),
                inventory.getId()
        )).thenReturn(Optional.of(slot));

        // Act

        // Ejecutamos el vaciado del slot
        service.emptySlot(userDetails, inventory.getId(), slot.getId());

        // Assert

        // Capturamos el slot actualizado
        ArgumentCaptor<InventorySlot> captor = ArgumentCaptor.forClass(InventorySlot.class);
        verify(inventorySlotRepository).save(captor.capture());

        // Validamos que el slot haya quedado vacío
        assertNull(captor.getValue().getItemStack());
    }

    /**
     * Error Path: el slot no existe para el usuario y el inventario indicados.
     *
     * El test valida que:
     * - Se obtenga correctamente el ID del usuario autenticado.
     * - No se encuentre el slot por su ID, usuario e inventario.
     * - Se lance la excepción InventorySlotNotFoundException.
     * - No se intente persistir ningún cambio.
     */
    @Test
    void emptySlotTest_InventorySlotNotFoundException(){
        // Arrange

        // Usuario autenticado
        UserDetailsImpl userDetails = mock(UserDetailsImpl.class);

        // Inventario del usuario
        Inventory inventory = new Inventory();
        inventory.setId(12L);

        // Slot inexistente
        InventorySlot slot = new InventorySlot();
        slot.setId(1L);

        // Simulamos la obtención del ID del usuario autenticado
        when(authService.getAuthenticatedUserId(userDetails))
                .thenReturn(77L);

        // Simulamos la obtención del usuario
        when(inventoryRepository.findByIdAndOwnerId(inventory.getId(), 77L))
                .thenReturn(Optional.of(inventory));

        // Simulamos que el slot no existe en el inventario
        when(inventorySlotRepository.findByIdAndInventoryId(
                slot.getId(),
                inventory.getId()
        )).thenReturn(Optional.empty());

        // Act + Assert

        // Se espera la excepción cuando el slot no es encontrado
        assertThrows(
                InventorySlotNotFoundException.class,
                () -> service.emptySlot(userDetails, inventory.getId(), slot.getId())
        );

        // Verificamos que nunca se haya intentado guardar el slot
        verify(inventorySlotRepository, never()).save(any(InventorySlot.class));
    }

    /**
     * Error Path: el slot ya está vacío.
     *
     * El test valida que:
     * - Se obtenga correctamente el ID del usuario autenticado.
     * - Se encuentre el slot dentro del inventario del usuario.
     * - El slot no tenga ningún ItemStack asignado.
     * - Se lance la excepción SlotAlreadyEmptyException.
     * - No se persista ningún cambio.
     */
    @Test
    void emptySlotTest_SlotAlreadyEmptyException(){
        // Arrange

        // Usuario autenticado
        UserDetailsImpl userDetails = mock(UserDetailsImpl.class);

        // Inventario del usuario
        Inventory inventory = new Inventory();
        inventory.setId(12L);

        // Slot existente pero vacío
        InventorySlot slot = new InventorySlot();
        slot.setId(1L);
        slot.setItemStack(null);

        // Simulamos la obtención del ID del usuario autenticado
        when(authService.getAuthenticatedUserId(userDetails))
                .thenReturn(77L);

        // Simulamos la obtención del usuario
        when(inventoryRepository.findByIdAndOwnerId(inventory.getId(), 77L))
                .thenReturn(Optional.of(inventory));

        // Simulamos la búsqueda exitosa del slot
        when(inventorySlotRepository.findByIdAndInventoryId(
                slot.getId(),
                inventory.getId()
        )).thenReturn(Optional.of(slot));

        // Act + Assert

        // Se espera la excepción cuando el slot ya está vacío
        assertThrows(
                SlotAlreadyEmptyException.class,
                () -> service.emptySlot(userDetails, inventory.getId(), slot.getId())
        );

        // Verificamos que nunca se haya intentado guardar el slot
        verify(inventorySlotRepository, never()).save(any(InventorySlot.class));
    }

    /**
     * Test para verificar la obtención paginada de los slots de un inventario.
     *
     * Escenario:
     * - El usuario está autenticado.
     * - El inventario existe y pertenece al usuario.
     * - Existen slots asociados a ese inventario.
     *
     * Resultado esperado:
     * - Se retorna una página con los slots mapeados correctamente a InventorySlotResponse.
     * - Se invocan los repositorios y el mapper correspondientes.
     */
    @Test
    void getSlotsTest() {

        // Arrange

        // Mock del usuario autenticado
        UserDetailsImpl userDetails = mock(UserDetailsImpl.class);

        // Mock de la paginación
        Pageable pageable = mock(Pageable.class);

        // Inventario perteneciente al usuario
        Inventory inventory = new Inventory();
        inventory.setId(12L);

        // Slot asociado al inventario
        InventorySlot slot = new InventorySlot();
        slot.setId(1L);
        slot.setSlotIndex(12);

        // Lista y página simulada de slots
        List<InventorySlot> slotsList = List.of(slot);
        Page<InventorySlot> slotsPage =
                new PageImpl<>(slotsList, pageable, slotsList.size());

        // Response esperado luego del mapeo
        InventorySlotResponse inventorySlotResponse = new InventorySlotResponse();
        inventorySlotResponse.setId(1L);
        inventorySlotResponse.setSlotIndex(12);

        // Simulamos el ID del usuario autenticado
        when(authService.getAuthenticatedUserId(userDetails))
                .thenReturn(77L);

        // Simulamos la búsqueda del inventario por ID y usuario
        when(inventoryRepository.findByIdAndOwnerId(inventory.getId(), 77L))
                .thenReturn(Optional.of(inventory));

        // Simulamos la obtención de los slots del inventario
        when(inventorySlotRepository.findByInventoryId(
                inventory.getId(), pageable))
                .thenReturn(slotsPage);

        // Simulamos el mapeo de entidad a response
        when(inventoryMapper.mapToInventorySlotResponse(slot))
                .thenReturn(inventorySlotResponse);

        // Act

        Page<InventorySlotResponse> res =
                service.getSlots(userDetails, inventory.getId(), pageable);

        // Assert

        // Verificamos que los datos retornados sean correctos
        assertEquals(1L, res.getContent().get(0).getId());
        assertEquals(12, res.getContent().get(0).getSlotIndex());

        // Verificamos que se llamen los métodos esperados
        verify(inventoryRepository).findByIdAndOwnerId(12L, 77L);
        verify(inventorySlotRepository)
                .findByInventoryId(12L, pageable);
        verify(inventoryMapper).mapToInventorySlotResponse(slot);
    }

    /**
     * Test para verificar que se lance una excepción cuando
     * el inventario no existe o no pertenece al usuario autenticado.
     *
     * Escenario:
     * - El usuario está autenticado.
     * - El inventario solicitado no se encuentra asociado al usuario.
     *
     * Resultado esperado:
     * - Se lanza InventoryNotFoundException.
     * - No se consulta la tabla de slots.
     */
    @Test
    void getSlots_InventoryNotFoundException() {

        // Arrange

        // Mock del usuario autenticado
        UserDetailsImpl userDetails = mock(UserDetailsImpl.class);

        // Inventario inexistente o no perteneciente al usuario
        Inventory inventory = new Inventory();
        inventory.setId(12L);

        // Mock de la paginación
        Pageable pageable = mock(Pageable.class);

        // Simulamos el ID del usuario autenticado
        when(authService.getAuthenticatedUserId(userDetails))
                .thenReturn(77L);

        // Simulamos que el inventario no se encuentra para ese usuario
        when(inventoryRepository.findByIdAndOwnerId(inventory.getId(), 77L))
                .thenReturn(Optional.empty());

        // Act + Assert

        // Se espera que el servicio lance la excepción correspondiente
        assertThrows(
                InventoryNotFoundException.class,
                () -> service.getSlots(userDetails, inventory.getId(), pageable)
        );

        // Verificamos que NO se consulten los slots del inventario
        verify(inventorySlotRepository, never())
                .findByInventoryId(anyLong(), any(Pageable.class));
    }
}
