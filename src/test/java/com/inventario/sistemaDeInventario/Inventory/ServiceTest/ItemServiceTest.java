package com.inventario.sistemaDeInventario.Inventory.ServiceTest;

import com.inventario.sistemaDeInventario.Auth.Service.AuthService;
import com.inventario.sistemaDeInventario.Config.Security.User.UserDetailsImpl;
import com.inventario.sistemaDeInventario.Exception.ItemAlreadyExistsException;
import com.inventario.sistemaDeInventario.Exception.ItemNotFoundException;
import com.inventario.sistemaDeInventario.Inventory.DTO.Request.ItemDTO;
import com.inventario.sistemaDeInventario.Inventory.DTO.Response.ItemResponse;
import com.inventario.sistemaDeInventario.Inventory.DTO.Response.MessageResponse;
import com.inventario.sistemaDeInventario.Inventory.Mapper.InventoryMapper;
import com.inventario.sistemaDeInventario.Inventory.Model.CategoryEnum;
import com.inventario.sistemaDeInventario.Inventory.Model.Item;
import com.inventario.sistemaDeInventario.Inventory.Repository.ItemRepository;
import com.inventario.sistemaDeInventario.Inventory.Service.ItemService;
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
import org.springframework.security.core.userdetails.UserDetails;

import java.util.List;
import java.util.Optional;

import static org.mockito.Mockito.*;
import static org.junit.jupiter.api.Assertions.*;

@ExtendWith(MockitoExtension.class)
public class ItemServiceTest {

    @Mock
    private ItemRepository itemRepository;

    @Mock
    private InventoryMapper inventoryMapper;

    @Mock
    private AuthService authService;

    @InjectMocks
    private ItemService service;

    // Variables comunes a todos los tests 315
    private UserDetailsImpl userDetailsImpl;
    private UserDetails userDetails;
    private Pageable pageable;

    @BeforeEach
    void setUpGlobal(){
        // Simulamos el UserDetails concreto usado por la aplicación
        userDetailsImpl = mock(UserDetailsImpl.class);

        // Simulamos el UserDetails recibido desde Spring Security
        userDetails = mock(UserDetails.class);

        // Paginacion mockeada
        pageable = mock(Pageable.class);
    }

    @Nested
    @DisplayName("createItemForUser()")
    class CreateItemForUserTests {

        private UserEntity user;
        private ItemDTO dto;

        @BeforeEach
        void setUp(){
            // Creamos un usuario ficticio que será devuelto por el AuthService
            user = new UserEntity();
            user.setUsername("usuario1");

            // DTO con los datos necesarios para crear el ítem
            dto = new ItemDTO();
            dto.setName("item1");
            dto.setCategory(CategoryEnum.BEBIDA);
            dto.setStackeable(true);
            dto.setMaxStackSize(12);
        }

        @Test
        @DisplayName("Debe crear un ítem para el usuario autenticado")
        void shouldCreateItemSuccessfully() {
            // Arrage

            // Creamos el item a partir de los datos del DTO
            Item item = new Item();
            item.setName(dto.getName());

            // Simulamos el comportamiento del AuthService devolviendo el usuario autenticado
            when(authService.getAuthenticatedUser(userDetails))
                    .thenReturn(user);

            // Act


            // Ejecutamos el metodo a testear
            MessageResponse res = service.createItemForUser(userDetails, dto);


            // Assert


            // Verificamos que el mensaje de respuesta sea correcto
            assertEquals("El item " + item.getName() + " ha sido creado", res.getMessage());

            // Capturamos el ítem que fue persistido en el repositorio
            ArgumentCaptor<Item> captor = ArgumentCaptor.forClass(Item.class);
            verify(itemRepository).save(captor.capture());

            Item itemCaptured = captor.getValue();

            // Validamos que el ítem guardado tenga los datos correctos
            assertEquals("item1", itemCaptured.getName());
            assertEquals("BEBIDA", itemCaptured.getCategory().name());
            assertTrue(itemCaptured.isStackeable());
        }

        @Test
        @DisplayName("Debe lanzar ItemAlreadyExistsException si el ítem ya existe")
        void shouldThrowItemAlreadyExistsException() {
            // Arrage

            // Simulamos la obtención del usuario autenticado
            when(authService.getAuthenticatedUser(userDetails))
                    .thenReturn(user);

            // Simulamos que el ítem ya existe para ese usuario
            when(itemRepository.existsByUserIdAndName(user.getId(), dto.getName()))
                    .thenReturn(true);


            // Act + Assert


            // Verificamos que se lance la excepción esperada
            assertThrows(
                    ItemAlreadyExistsException.class,
                    () -> service.createItemForUser(userDetails, dto)
            );

            // Confirmamos que no se haya intentado guardar ningún ítem
            verify(itemRepository, never()).save(any(Item.class));
        }
    }

    @Nested
    @DisplayName("Obtención de ítems del usuario autenticado")
    class GetUserItems {

        private Item item;
        private ItemResponse itemResponse;

        @BeforeEach
        void setUp(){
            // Item de prueba
            item = new Item();
            item.setName("item1");

            // Respuesta mapeada esperada
            itemResponse = new ItemResponse();
            itemResponse.setName(item.getName());
        }

        @Test
        @DisplayName("Devuelve todos los ítems cuando no se aplica filtro por nombre")
        void shouldReturnAllItemsWithoutNameFilter() {
            // Arrage

            List<Item> items = List.of(item);

            // Página simulada de ítems
            Page<Item> page = new PageImpl<>(items, pageable, items.size());

            // Simulamos el ID del usuario autenticado
            when(userDetailsImpl.getId())
                    .thenReturn(12L);

            // Simulamos la consulta al repositorio
            when(itemRepository.findByUserId(12L, pageable))
                    .thenReturn(page);

            // Simulamos el mapeo de entidad a DTO
            when(inventoryMapper.mapToItemResponse(item))
                    .thenReturn(itemResponse);


            // Act
            Page<ItemResponse> result = service.getUserItems(userDetailsImpl, pageable);


            // Assert
            assertNotNull(result);
            assertEquals(1, result.getContent().size());
            assertEquals("item1", result.getContent().get(0).getName());
        }

        @Test
        @DisplayName("Devuelve los ítems que comienzan con el nombre indicado")
        void shouldReturnItemsFilteredByName() {
            // Arrage

            List<Item> items = List.of(item);

            Page<Item> itemPage = new PageImpl<>(items, pageable, items.size());

            when(userDetailsImpl.getId())
                    .thenReturn(12L);

            // Simulamos la búsqueda filtrada por nombre
            when(itemRepository.findByUserIdAndNameStartsWith(12L, "item1", pageable))
                    .thenReturn(itemPage);

            when(inventoryMapper.mapToItemResponse(item))
                    .thenReturn(itemResponse);


            // Act
            Page<ItemResponse> result = service.getUserItemsByName(userDetailsImpl, "item1", pageable);


            // Assert
            assertNotNull(result);
            assertEquals(1, result.getContent().size());
            assertEquals("item1", result.getContent().get(0).getName());
        }
    }

    @Nested
    @DisplayName("deleteItem()")
    class DeleteItemTests {

        private Item item;

        @BeforeEach
        void setUp(){
            // Creamos el item para retornar
            item = new Item();
            item.setId(1L);
            item.setName("item1");
        }

        @Test
        @DisplayName("Debe eliminar el ítem cuando existe y pertenece al usuario")
        void shouldDeleteItemSuccessfully() {
            // Arrage

            when(userDetailsImpl.getId())
                    .thenReturn(12L);

            when(itemRepository.findByIdAndUserId(item.getId(), 12L))
                    .thenReturn(Optional.of(item));

            // Act
            service.deleteItem(userDetailsImpl, item.getId());

            // Assert
            verify(itemRepository).delete(any(Item.class));
        }

        @Test
        @DisplayName("Debe lanzar ItemNotFoundException cuando el ítem no existe")
        void shouldThrowItemNotFoundException() {
            // Arrage

            when(userDetailsImpl.getId())
                    .thenReturn(12L);

            when(itemRepository.findByIdAndUserId(item.getId(), 12L))
                    .thenReturn(Optional.empty());

            // Act + Assert
            assertThrows(
                    ItemNotFoundException.class,
                    () -> service.deleteItem(userDetailsImpl, item.getId())
            );

            verify(itemRepository, never()).delete(any(Item.class));
        }
    }
}