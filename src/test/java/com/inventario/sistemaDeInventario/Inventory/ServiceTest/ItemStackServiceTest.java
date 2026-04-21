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
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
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

    private UserDetailsImpl userDetailsImpl;
    private UserEntity user;

    @BeforeEach
    void setUpGlobal(){
        // Usuario autenticado, obteniendo ID
        userDetailsImpl = mock(UserDetailsImpl.class);

        // Usuario dueño del inventario
        user = new UserEntity();
        user.setId(12L);
    }

    @Nested
    @DisplayName("createItemStack()")
    class CreateItemStackTests {

        private ItemStackDTO stackDto;

        @BeforeEach
        void setUp(){
            // DTO con la información del stack a crear
            stackDto = new ItemStackDTO();
            stackDto.setQuantity(12);
            stackDto.setItemName("producto1");
            stackDto.setInventoryName("inventario1");
        }

        @Test
        @DisplayName("Debe crear un stack de ítems correctamente")
        void shouldCreateItemStackSuccessfully() {
            // Arrange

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
            when(authService.getAuthenticatedUser(userDetailsImpl))
                    .thenReturn(user);

            // Simulamos la búsqueda del ítem
            when(itemRepository.findByName(stackDto.getItemName()))
                    .thenReturn(Optional.of(item));

            // Simulamos la búsqueda del inventario por usuario y nombre
            when(inventoryRepository.findByOwnerIdAndName(user.getId(), stackDto.getInventoryName()))
                    .thenReturn(Optional.of(inventory));

            // Act

            // Ejecutamos la creación del stack
            MessageResponse res = service.createItemStack(stackDto, userDetailsImpl);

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

        @Test
        @DisplayName("Debe lanzar ItemNotFoundException cuando el ítem no existe")
        void shouldThrowItemNotFoundException() {
            // Arrange

            // Simulamos la obtención del usuario autenticado
            when(authService.getAuthenticatedUser(userDetailsImpl))
                    .thenReturn(user);

            // Simulamos que el ítem no existe
            when(itemRepository.findByName(stackDto.getItemName()))
                    .thenReturn(Optional.empty());

            // Act + Assert

            // Se espera la excepción cuando el ítem no es encontrado
            assertThrows(
                    ItemNotFoundException.class,
                    () -> service.createItemStack(stackDto, userDetailsImpl)
            );

            // Verificamos que nunca se haya intentado guardar el stack
            verify(itemStackRepository, never()).save(any(ItemStack.class));
        }

        @Test
        @DisplayName("Debe lanzar InventoryNotFoundException cuando el inventario no existe")
        void shouldThrowInventoryNotFoundException() {
            // Arrange

            // Ítem existente con stack permitido
            Item item = new Item();
            item.setMaxStackSize(30);

            // Simulamos la obtención del usuario autenticado
            when(authService.getAuthenticatedUser(userDetailsImpl))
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
                    () -> service.createItemStack(stackDto, userDetailsImpl)
            );

            // Verificamos que nunca se haya intentado guardar el stack
            verify(itemStackRepository, never()).save(any(ItemStack.class));
        }

        @Test
        @DisplayName("Debe lanzar InvalidQuantityException cuando la cantidad es inválida")
        void shouldThrowInvalidQuantityException() {
            // Arrange

            // Establecemos una cantidad invalida
            stackDto.setQuantity(-10);

            // Ítem existente
            Item item = new Item();
            item.setMaxStackSize(10);

            // Simulamos la obtención del usuario autenticado
            when(authService.getAuthenticatedUser(userDetailsImpl))
                    .thenReturn(user);

            // Simulamos la búsqueda exitosa del ítem
            when(itemRepository.findByName(stackDto.getItemName()))
                    .thenReturn(Optional.of(item));

            // Act + Assert

            // Se espera la excepción por cantidad inválida
            assertThrows(
                    InvalidQuantityException.class,
                    () -> service.createItemStack(stackDto, userDetailsImpl)
            );

            // Verificamos que nunca se haya intentado guardar el stack
            verify(itemStackRepository, never()).save(any(ItemStack.class));
        }

        @Test
        @DisplayName("Debe lanzar StackOverflowException cuando se supera el tamaño máximo del stack")
        void shouldThrowStackOverflowException() {
            // Arrange

            // DTO con cantidad mayor al máximo permitido
            stackDto.setQuantity(20);

            // Ítem con stack máximo menor a la cantidad solicitada
            Item item = new Item();
            item.setMaxStackSize(10);

            // Simulamos la obtención del usuario autenticado
            when(authService.getAuthenticatedUser(userDetailsImpl))
                    .thenReturn(user);

            // Simulamos la búsqueda exitosa del ítem
            when(itemRepository.findByName(stackDto.getItemName()))
                    .thenReturn(Optional.of(item));

            // Act + Assert

            // Se espera la excepción por superar el tamaño máximo del stack
            assertThrows(
                    StackOverflowException.class,
                    () -> service.createItemStack(stackDto, userDetailsImpl)
            );

            // Verificamos que nunca se haya intentado guardar el stack
            verify(itemStackRepository, never()).save(any(ItemStack.class));
        }
    }

    @Nested
    @DisplayName("removeItemFromInventory()")
    class RemoveItemFromInventoryTests {

        private ItemStack itemStack;

        @BeforeEach
        void setUp(){
            // Stack del inventario
            itemStack = new ItemStack();
            itemStack.setId(1L);
        }

        @Test
        @DisplayName("Debe eliminar el stack del inventario correctamente")
        void shouldRemoveItemStackSuccessfully() {
            // Arrange

            // Creamos un inventario valido
            Inventory inventory = new Inventory();
            inventory.setId(2L);
            inventory.setOwner(user);
            user.setUserInventories(List.of(inventory));

            // Creamos un slot valido para el stack
            InventorySlot slot = new InventorySlot();
            slot.setInventory(inventory);
            inventory.setSlots(List.of(slot));
            itemStack.setSlot(slot);

            // Simulamos la obtención del ID del usuario autenticado
            when(authService.getAuthenticatedUserId(userDetailsImpl))
                    .thenReturn(12L);

            // Simulamos la búsqueda del stack por usuario e inventario
            when(itemStackRepository.findById(itemStack.getId()))
                    .thenReturn(Optional.of(itemStack));

            // Act

            // Ejecutamos la eliminación del stack
            service.removeItemFromInventory(userDetailsImpl, 2L, itemStack.getId());

            // Assert

            // Verificamos que el stack haya sido eliminado
            verify(itemStackRepository).delete(any(ItemStack.class));
        }

        @Test
        @DisplayName("Debe lanzar StackNotFoundException cuando el stack no existe")
        void shouldThrowStackNotFoundExceptionWhenStackDoesNotExist() {
            // Arrange

            // Simulamos la obtención del ID del usuario autenticado
            when(authService.getAuthenticatedUserId(userDetailsImpl))
                    .thenReturn(user.getId());

            // Simulamos que el stack no existe para ese usuario
            when(itemStackRepository.findById(itemStack.getId()))
                    .thenReturn(Optional.empty());

            // Act + Assert

            // Se espera la excepción cuando el stack no es encontrado
            assertThrows(
                    StackNotFoundException.class,
                    () -> service.removeItemFromInventory(userDetailsImpl, 2L, itemStack.getId())
            );

            // Verificamos que nunca se haya intentado eliminar el stack
            verify(itemStackRepository, never()).delete(any(ItemStack.class));
        }
    }

    @Nested
    @DisplayName("emptySlot()")
    class EmptySlotTests {

        private Inventory inventory;
        private InventorySlot slot;

        @BeforeEach
        void setUp(){
            // Inventario del usuario
            inventory = new Inventory();
            inventory.setId(15L);

            // Creamos slot
            slot = new InventorySlot();
            slot.setId(1L);
        }
        @Test
        @DisplayName("Happy Path: vaciar un slot del inventario correctamente")
        void emptySlot_success() {
            // Arrange

            // Stack presente en el slot
            ItemStack itemStack = new ItemStack();

            // Slot con un ItemStack asignado
            slot.setItemStack(itemStack);

            // Simulamos la obtención del ID del usuario autenticado
            when(authService.getAuthenticatedUserId(userDetailsImpl))
                    .thenReturn(user.getId());

            // Simulamos la obtención del inventario del usuario
            when(inventoryRepository.findByIdAndOwnerId(inventory.getId(), user.getId()))
                    .thenReturn(Optional.of(inventory));

            // Simulamos la búsqueda del slot por usuario e inventario
            when(inventorySlotRepository.findByIdAndInventoryId(
                    slot.getId(),
                    inventory.getId()
            )).thenReturn(Optional.of(slot));

            // Act

            // Ejecutamos el vaciado del slot
            service.emptySlot(userDetailsImpl, inventory.getId(), slot.getId());

            // Assert

            // Capturamos el slot actualizado
            ArgumentCaptor<InventorySlot> captor = ArgumentCaptor.forClass(InventorySlot.class);
            verify(inventorySlotRepository).save(captor.capture());

            // Validamos que el slot haya quedado vacío
            assertNull(captor.getValue().getItemStack());
        }

        @Test
        @DisplayName("Error Path: el slot no existe para el usuario y el inventario")
        void emptySlot_inventorySlotNotFound() {
            // Arrange

            // Simulamos la obtención del ID del usuario autenticado
            when(authService.getAuthenticatedUserId(userDetailsImpl))
                    .thenReturn(user.getId());

            // Simulamos la obtención del usuario
            when(inventoryRepository.findByIdAndOwnerId(inventory.getId(), user.getId()))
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
                    () -> service.emptySlot(userDetailsImpl, inventory.getId(), slot.getId())
            );

            // Verificamos que nunca se haya intentado guardar el slot
            verify(inventorySlotRepository, never()).save(any(InventorySlot.class));
        }

        @Test
        @DisplayName("Error Path: el slot ya está vacío")
        void emptySlot_slotAlreadyEmpty() {
            // Arrange

            // Slot existente pero vacío
            slot.setItemStack(null);

            // Simulamos la obtención del ID del usuario autenticado
            when(authService.getAuthenticatedUserId(userDetailsImpl))
                    .thenReturn(user.getId());

            // Simulamos la obtención del usuario
            when(inventoryRepository.findByIdAndOwnerId(inventory.getId(), user.getId()))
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
                    () -> service.emptySlot(userDetailsImpl, inventory.getId(), slot.getId())
            );

            // Verificamos que nunca se haya intentado guardar el slot
            verify(inventorySlotRepository, never()).save(any(InventorySlot.class));
        }
    }

    @Nested
    @DisplayName("getSlots()")
    class GetSlotsTests {

        @Test
        @DisplayName("Happy Path: obtener los slots paginados de un inventario del usuario")
        void getSlots_success() {
            // Arrange

            // Mock de la paginación
            Pageable pageable = mock(Pageable.class);

            // Inventario perteneciente al usuario
            Inventory inventory = new Inventory();
            inventory.setId(15L);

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
            when(authService.getAuthenticatedUserId(userDetailsImpl))
                    .thenReturn(user.getId());

            // Simulamos la búsqueda del inventario por ID y usuario
            when(inventoryRepository.findByIdAndOwnerId(inventory.getId(), user.getId()))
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
                    service.getSlots(userDetailsImpl, inventory.getId(), pageable);

            // Assert

            // Verificamos que los datos retornados sean correctos
            assertEquals(1L, res.getContent().get(0).getId());
            assertEquals(12, res.getContent().get(0).getSlotIndex());

            // Verificamos que se llamen los métodos esperados
            verify(inventoryRepository).findByIdAndOwnerId(15L, 12L);
            verify(inventorySlotRepository)
                    .findByInventoryId(15L, pageable);
            verify(inventoryMapper).mapToInventorySlotResponse(slot);
        }

        @Test
        @DisplayName("Error Path: el inventario no existe o no pertenece al usuario")
        void getSlots_inventoryNotFound() {
            // Arrange

            // Inventario inexistente o no perteneciente al usuario
            Inventory inventory = new Inventory();
            inventory.setId(15L);

            // Mock de la paginación
            Pageable pageable = mock(Pageable.class);

            // Simulamos el ID del usuario autenticado
            when(authService.getAuthenticatedUserId(userDetailsImpl))
                    .thenReturn(user.getId());

            // Simulamos que el inventario no se encuentra para ese usuario
            when(inventoryRepository.findByIdAndOwnerId(inventory.getId(), user.getId()))
                    .thenReturn(Optional.empty());

            // Act + Assert

            // Se espera que el servicio lance la excepción correspondiente
            assertThrows(
                    InventoryNotFoundException.class,
                    () -> service.getSlots(userDetailsImpl, inventory.getId(), pageable)
            );

            // Verificamos que NO se consulten los slots del inventario
            verify(inventorySlotRepository, never())
                    .findByInventoryId(anyLong(), any(Pageable.class));
        }
    }
}
