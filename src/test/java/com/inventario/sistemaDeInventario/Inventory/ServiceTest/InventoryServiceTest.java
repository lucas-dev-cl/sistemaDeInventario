package com.inventario.sistemaDeInventario.Inventory.ServiceTest;

import com.inventario.sistemaDeInventario.Auth.Service.AuthService;
import com.inventario.sistemaDeInventario.Config.Security.User.UserDetailsImpl;
import com.inventario.sistemaDeInventario.Exception.InventoryLimitExceededException;
import com.inventario.sistemaDeInventario.Exception.InventoryNameAlreadyExistsException;
import com.inventario.sistemaDeInventario.Exception.InventoryNotFoundException;
import com.inventario.sistemaDeInventario.Inventory.DTO.Request.InventoryDTO;
import com.inventario.sistemaDeInventario.Inventory.DTO.Response.InventoryResponse;
import com.inventario.sistemaDeInventario.Inventory.DTO.Response.MessageResponse;
import com.inventario.sistemaDeInventario.Inventory.Mapper.InventoryMapper;
import com.inventario.sistemaDeInventario.Inventory.Model.Inventory;
import com.inventario.sistemaDeInventario.Inventory.Repository.InventoryRepository;
import com.inventario.sistemaDeInventario.Inventory.Service.InventoryService;
import com.inventario.sistemaDeInventario.Plan.Model.PlanEntity;
import com.inventario.sistemaDeInventario.User.Model.UserEntity;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.core.userdetails.UserDetails;

import java.util.List;
import java.util.Optional;

import static org.mockito.Mockito.*;
import static org.junit.jupiter.api.Assertions.*;

@ExtendWith(MockitoExtension.class)
public class InventoryServiceTest {

    @Mock
    private InventoryRepository inventoryRepository;

    @Mock
    private InventoryMapper inventoryMapper;

    @Mock
    private AuthService authService;

    @InjectMocks
    private InventoryService service;

    /**
     * Verifica la creación correcta de un inventario para el usuario autenticado.
     *
     * Se valida que:
     * - El usuario autenticado sea obtenido correctamente.
     * - El inventario se cree con el nombre y la cantidad de slots indicados.
     * - El inventario quede asociado al usuario.
     * - Los slots del inventario se inicialicen correctamente.
     * - El inventario sea persistido en la base de datos.
     */
    @Test
    void createInventoryTest(){
        // Arrage


        // DTO con los datos necesarios para crear el inventario
        InventoryDTO dto = new InventoryDTO();
        dto.setName("inventario1");
        dto.setMaxSlots(20);

        // Simulamos el UserDetails recibido desde Spring Security
        UserDetails userDetails = mock(UserDetails.class);

        // Creamos plan del usuario
        PlanEntity plan = new PlanEntity();
        plan.setMaxInventories(1);

        // Usuario ficticio que será retornado por el AuthService
        UserEntity user = new UserEntity();
        user.setUsername("usuario1");
        user.setPlan(plan);

        // Simulamos que no haya ningun inventario creado
        when(inventoryRepository.countByOwnerId(user.getId()))
                .thenReturn(0);

        // Simulamos la obtención del usuario autenticado
        when(authService.getAuthenticatedUser(userDetails))
                .thenReturn(user);


        // Act

        // Ejecutamos el metodo a testear
        MessageResponse res = service.createInventory(dto, userDetails);

        // Assert

        // Verificamos el mensaje de respuesta
        assertEquals("El inventario para el usuario " + user.getUsername() + " ha sido creado", res.getMessage());

        // Capturamos el inventario que fue persistido
        ArgumentCaptor<Inventory> captor = ArgumentCaptor.forClass(Inventory.class);
        verify(inventoryRepository).save(captor.capture());

        Inventory inventoryCaptured = captor.getValue();

        // Validamos que el inventario tenga slots inicializados
        assertNotNull(inventoryCaptured.getSlots());
        assertEquals(user, inventoryCaptured.getOwner());

        // Validamos que el inventario pertenezca al usuario correcto
        assertEquals("inventario1", inventoryCaptured.getName());

        // Validamos los datos del inventario
        assertEquals(20, inventoryCaptured.getMaxSlots());
        assertFalse(inventoryCaptured.getSlots().isEmpty());
    }

    /**
     * Verifica que no se permita crear un inventario con un nombre
     * que ya existe para el mismo usuario.
     *
     * Se comprueba que:
     * - Se detecte la existencia previa del inventario.
     * - Se lance InventoryNameAlreadyExistsException.
     * - No se persista ningún inventario en la base de datos.
     */
    @Test
    void createInventory_InventoryNameAlreadyExistsException(){
        // Arrage


        // DTO con un nombre de inventario duplicado
        InventoryDTO dto = new InventoryDTO();
        dto.setName("inventario1");

        // Simulamos el UserDetails autenticado
        UserDetails userDetails = mock(UserDetails.class);

        // Creamos plan del usuario
        PlanEntity plan = new PlanEntity();
        plan.setMaxInventories(1);

        // Usuario ficticio con ID
        UserEntity user = new UserEntity();
        user.setId(2L);
        user.setPlan(plan);

        // Simulamos que no tiene inventarios creados
        when(inventoryRepository.countByOwnerId(user.getId()))
                .thenReturn(0);

        // Simulamos la obtención del usuario autenticado
        when(authService.getAuthenticatedUser(userDetails))
                .thenReturn(user);

        // Simulamos que el inventario ya existe para ese usuario
        when(inventoryRepository.existsByOwnerIdAndName(user.getId(), dto.getName()))
                .thenReturn(true);

        // Act + Assert

        // Verificamos que se lance la excepción esperada
        assertThrows(
                InventoryNameAlreadyExistsException.class,
                () -> service.createInventory(dto, userDetails)
        );

        // Confirmamos que no se haya intentado guardar ningún inventario
        verify(inventoryRepository, never()).save(any(Inventory.class));
    }

    @Test
    void createInventory_InventoryLimitExceededException(){
        // Arrage


        // DTO con un nombre de inventario duplicado
        InventoryDTO dto = new InventoryDTO();
        dto.setName("inventario1");

        // Simulamos el UserDetails autenticado
        UserDetails userDetails = mock(UserDetails.class);

        // Creamos plan del usuario
        PlanEntity plan = new PlanEntity();
        plan.setMaxInventories(1);

        // Usuario ficticio con ID
        UserEntity user = new UserEntity();
        user.setId(2L);
        user.setPlan(plan);

        // Simulamos que no tiene inventarios creados
        when(inventoryRepository.countByOwnerId(user.getId()))
                .thenReturn(1);

        // Simulamos la obtención del usuario autenticado
        when(authService.getAuthenticatedUser(userDetails))
                .thenReturn(user);

        // Act + Assert

        // Verificamos que se lance la excepción esperada
        assertThrows(
                InventoryLimitExceededException.class,
                () -> service.createInventory(dto, userDetails)
        );

        // Confirmamos que no se haya intentado guardar ningún inventario
        verify(inventoryRepository, never()).save(any(Inventory.class));
    }

    /**
     * Verifica que se pueda obtener correctamente un inventario por nombre
     * cuando este existe y pertenece al usuario autenticado.
     *
     * Se comprueba que:
     * - Se obtenga el ID del usuario autenticado.
     * - Se busque el inventario por ownerId y nombre.
     * - El inventario encontrado se mapee a InventoryResponse.
     * - Se retorne una respuesta no nula con el nombre correcto.
     */
    @Test
    void getInventoryByNameTest(){
        // Arrage

        // Simulamos el UserDetails autenticado
        UserDetailsImpl userDetails = mock(UserDetailsImpl.class);

        // Usuario ficticio
        UserEntity user = new UserEntity();
        user.setId(12L);
        user.setUsername("usuario1");

        // Inventario existente
        Inventory inventory = new Inventory();
        inventory.setName("inventario1");
        String name = "inventario1";

        // Response esperada
        InventoryResponse res = new InventoryResponse();
        res.setName(inventory.getName());

        // Simulamos la obtención del ID del usuario autenticado
        when(authService.getAuthenticatedUserId(userDetails))
                .thenReturn(12L);

        // Simulamos la búsqueda del inventario por usuario y nombre
        when(inventoryRepository.findByOwnerIdAndNameStartingWith(12L, name))
                .thenReturn(List.of(inventory));

        // Simulamos el mapeo del inventario a response
        when(inventoryMapper.mapToInventoryResponse(inventory))
                .thenReturn(res);

        // Act
        List<InventoryResponse> result = service.getInventoryByName(name, userDetails);

        // Assert
        assertNotNull(result);
        assertEquals("inventario1", result.get(0).getName());
    }

    /**
     * Verifica que se elimine correctamente un inventario
     * cuando este existe en la base de datos.
     *
     * Se comprueba que:
     * - El inventario se obtenga por ID.
     * - Se invoque el método delete del repositorio.
     */
    @Test
    void deleteInventoryTest(){
        // Arrage

        Long inventoryId = 12L;

        // Inventario existente
        Inventory inventory = new Inventory();
        inventory.setName("inventario1");

        // Simulamos la búsqueda del inventario por ID
        when(inventoryRepository.findById(inventoryId))
                .thenReturn(Optional.of(inventory));

        // Act
        service.deleteInventory(inventoryId);

        // Assert
        verify(inventoryRepository).delete(any(Inventory.class));
    }

    /**
     * Verifica que se lance InventoryNotFoundException
     * cuando se intenta eliminar un inventario que no existe.
     *
     * Se comprueba que:
     * - El repositorio no encuentre el inventario por ID.
     * - Se lance InventoryNotFoundException.
     */
    @Test
    void deleteInventory_InventoryNotFoundException(){
        // Arrage

        Long inventoryId = 12L;

        // Simulamos que el inventario no existe
        when(inventoryRepository.findById(inventoryId))
                .thenReturn(Optional.empty());

        // Act + Assert
        assertThrows(
                InventoryNotFoundException.class,
                () -> service.deleteInventory(inventoryId)
        );
    }

    /**
     * Verifica que se obtengan correctamente todos los inventarios
     * pertenecientes al usuario autenticado.
     *
     * Se comprueba que:
     * - Se obtenga el usuario autenticado.
     * - Se recorra la lista de inventarios del usuario.
     * - Cada inventario se mapee a InventoryResponse.
     * - Se retorne una lista no nula con los datos esperados.
     */
    @Test
    void getUserInventoriesTest(){
        // Simulamos el UserDetails autenticado
        UserDetailsImpl userDetails = mock(UserDetailsImpl.class);
        String username = "usuario1";

        // Inventario del usuario
        Inventory inventory = new Inventory();
        inventory.setName("inventario1");

        // Usuario con inventarios asociados
        UserEntity user = new UserEntity();
        user.setUsername(username);
        user.setUserInventories(List.of(inventory));

        // Response esperada
        InventoryResponse res = new InventoryResponse();
        res.setName(inventory.getName());

        // Simulamos la obtención del usuario autenticado
        when(authService.getAuthenticatedUser(userDetails))
                .thenReturn(user);

        // Simulamos el mapeo de inventario a response
        when(inventoryMapper.mapToInventoryResponse(inventory))
                .thenReturn(res);

        // Act
        List<InventoryResponse> inventories = service.getUserInventories(userDetails);

        // Assert
        assertNotNull(inventories);
        assertEquals("inventario1", inventories.get(0).getName());
    }

    /**
     * Verifica que se edite correctamente un inventario
     * perteneciente al usuario autenticado.
     *
     * Se comprueba que:
     * - Se obtenga el ID del usuario autenticado.
     * - Se busque el inventario por ID y ownerId.
     * - Se actualicen los campos editables del inventario.
     * - Se persistan los cambios en la base de datos.
     * - Se retorne un mensaje de confirmación.
     */
    @Test
    void editUserInventoryTest(){
        // Arrage

        // Simulamos el UserDetails autenticado
        UserDetailsImpl userDetails = mock(UserDetailsImpl.class);

        // DTO con los nuevos datos del inventario
        InventoryDTO dto = new InventoryDTO();
        dto.setName("inventario1");
        dto.setMaxSlots(12);

        // Inventario existente
        Inventory inventory = new Inventory();
        inventory.setName(dto.getName());
        inventory.setMaxSlots(dto.getMaxSlots());

        // Simulamos la obtención del ID del usuario autenticado
        when(authService.getAuthenticatedUserId(userDetails))
                .thenReturn(12L);

        // Simulamos la búsqueda del inventario por ID y usuario
        when(inventoryRepository.findByIdAndOwnerId(1L, 12L))
                .thenReturn(Optional.of(inventory));

        // Act
        MessageResponse res = service.editUserInventory(userDetails, dto, 1L);

        // Assert
        assertEquals("El inventario ha sido actualizado", res.getMessage());

        // Capturamos el inventario guardado para validar sus valores
        ArgumentCaptor<Inventory> captor = ArgumentCaptor.forClass(Inventory.class);

        verify(inventoryRepository).save(captor.capture());

        Inventory inventoryCaptured = captor.getValue();

        assertEquals("inventario1", inventoryCaptured.getName());
        assertEquals(12, inventoryCaptured.getMaxSlots());
    }

    /**
     * Verifica que se lance InventoryNotFoundException
     * cuando se intenta editar un inventario
     * que no existe o no pertenece al usuario autenticado.
     *
     * Se comprueba que:
     * - Se obtenga el ID del usuario autenticado.
     * - El repositorio no encuentre el inventario por ID y ownerId.
     * - Se lance InventoryNotFoundException.
     * - No se intente guardar ningún inventario.
     */
    @Test
    void editUserInventoryTest_InventoryNotFoundException(){
        // Arrage

        // Simulamos el UserDetails autenticado
        UserDetailsImpl userDetails = mock(UserDetailsImpl.class);

        // DTO vacío (no se llega a usar por la excepción)
        InventoryDTO dto = new InventoryDTO();

        // Simulamos la obtención del ID del usuario autenticado
        when(authService.getAuthenticatedUserId(userDetails))
                .thenReturn(12L);

        // Simulamos que el inventario no existe o no pertenece al usuario
        when(inventoryRepository.findByIdAndOwnerId(1L, 12L))
                .thenReturn(Optional.empty());

        // Act + Assert
        assertThrows(
                InventoryNotFoundException.class,
                () -> service.editUserInventory(userDetails, dto, 1L)
        );

        // Verificamos que no se intente persistir ningún inventario
        verify(inventoryRepository, never()).save(any(Inventory.class));
    }


}
