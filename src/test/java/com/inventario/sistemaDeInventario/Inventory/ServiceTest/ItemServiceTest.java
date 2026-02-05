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

    /**
     * Verifica que se cree correctamente un ítem para el usuario autenticado.
     *
     * El test comprueba que:
     * - Se obtenga correctamente el usuario autenticado.
     * - El ítem se construya con los datos del DTO.
     * - El ítem sea persistido en el repositorio.
     * - El mensaje de respuesta sea el esperado.
     */
    @Test
    void createItemToInventoryTest(){
        // Arrage


        // Simulamos el UserDetails recibido desde Spring Security
        UserDetails userDetails = mock(UserDetails.class);

        // Creamos un usuario ficticio que será devuelto por el AuthService
        UserEntity user = new UserEntity();
        user.setUsername("usuario1");

        // DTO con los datos necesarios para crear el ítem
        ItemDTO dto = new ItemDTO();
        dto.setName("item1");
        dto.setCategory(CategoryEnum.BEBIDA);
        dto.setStackeable(true);

        Item item = new Item();
        item.setName(dto.getName());
        item.setCategory(dto.getCategory());
        item.setStackeable(dto.getStackeable());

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

    /**
     * Verifica que se lance una excepción cuando se intenta crear
     * un ítem que ya existe para el usuario autenticado.
     *
     * El test asegura que:
     * - Se detecte la existencia previa del ítem.
     * - Se lance ItemAlreadyExistsException.
     * - No se persista ningún ítem en el repositorio.
     */
    @Test
    void createItemForUser_ItemAlreadyExistsException(){
        // Arrage


        // Simulamos el UserDetails autenticado
        UserDetails userDetails = mock(UserDetails.class);


        // Usuario ficticio
        UserEntity user = new UserEntity();
        user.setUsername("usuario1");

        // DTO con un nombre que ya existe
        ItemDTO dto = new ItemDTO();
        dto.setName("item1");
        dto.setCategory(CategoryEnum.BEBIDA);
        dto.setStackeable(true);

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

    /**
     * Obtiene todos los ítems del usuario autenticado sin aplicar
     * ningún filtro por nombre.
     *
     * El test valida que:
     * - Se consulten los ítems del usuario por su ID.
     * - Los ítems se mapeen correctamente a ItemResponse.
     * - La paginación funcione correctamente.
     */
    @Test
    void getUserItemsTest(){
        // Arrage


        // Simulamos el UserDetails concreto usado por la aplicación
        UserDetailsImpl userDetails = mock(UserDetailsImpl.class);

        // Paginación simulada
        Pageable pageable = mock(Pageable.class);
        Long userId = 12L;

        // Ítem de prueba
        Item item = new Item();
        item.setName("item1");

        List<Item> items = List.of(item);

        // Página simulada de ítems
        Page<Item> page = new PageImpl<>(items, pageable, items.size());

        // Respuesta mapeada esperada
        ItemResponse itemRes = new ItemResponse();
        itemRes.setName(item.getName());

        // Simulamos el ID del usuario autenticado
        when(userDetails.getId())
                .thenReturn(userId);

        // Simulamos la consulta al repositorio
        when(itemRepository.findByUserId(userId, pageable))
                .thenReturn(page);

        // Simulamos el mapeo de entidad a DTO
        when(inventoryMapper.mapToItemResponse(item))
                .thenReturn(itemRes);


        // Act
        Page<ItemResponse> result = service.getUserItems(userDetails, pageable);


        // Assert
        assertNotNull(result);
        assertEquals(1, result.getContent().size());
        assertEquals("item1", result.getContent().get(0).getName());
    }

    /**
     * Obtiene los ítems del usuario autenticado filtrados por nombre,
     * permitiendo búsquedas parciales (startsWith).
     *
     * El test comprueba que:
     * - Se aplique correctamente el filtro por nombre.
     * - Los ítems se mapeen a ItemResponse.
     * - La página resultante contenga los datos esperados.
     */
    @Test
    void getUserItemsByNameTest(){
        // Arrage


        UserDetailsImpl userDetails = mock(UserDetailsImpl.class);
        Pageable pageable = mock(Pageable.class);
        String name = "galleta";
        Long userId = 12L;

        // Ítem que coincide con el filtro
        Item item = new Item();
        item.setName("galleta");

        List<Item> items = List.of(item);

        Page<Item> itemPage = new PageImpl<>(items, pageable, items.size());

        ItemResponse itemResponse = new ItemResponse();
        itemResponse.setName(item.getName());

        when(userDetails.getId())
                .thenReturn(userId);

        // Simulamos la búsqueda filtrada por nombre
        when(itemRepository.findByUserIdAndNameStartsWith(userId, name, pageable))
                .thenReturn(itemPage);

        when(inventoryMapper.mapToItemResponse(item))
                .thenReturn(itemResponse);


        // Act
        Page<ItemResponse> result = service.getUserItemsByName(userDetails, name, pageable);


        // Assert
        assertNotNull(result);
        assertEquals(1, result.getContent().size());
        assertEquals("galleta", result.getContent().get(0).getName());
    }

    @Test
    void deleteItemTest(){
        UserDetailsImpl userDetails = mock(UserDetailsImpl.class);

        Item item = new Item();
        item.setId(1L);
        item.setName("item1");

        when(userDetails.getId())
                .thenReturn(12L);

        when(itemRepository.findByIdAndUserId(item.getId(), 12L))
                .thenReturn(Optional.of(item));

        service.deleteItem(userDetails, item.getId());

        verify(itemRepository).delete(any(Item.class));
    }

    @Test
    void deleteItemTest_ItemNotFoundException(){
        UserDetailsImpl userDetails = mock(UserDetailsImpl.class);

        Item item = new Item();
        item.setId(1L);
        item.setName("item1");

        when(userDetails.getId())
                .thenReturn(12L);

        when(itemRepository.findByIdAndUserId(item.getId(), 12L))
                .thenReturn(Optional.empty());

        assertThrows(
                ItemNotFoundException.class,
                () -> service.deleteItem(userDetails, item.getId())
        );

        verify(itemRepository, never()).delete(any(Item.class));
    }
}
