package com.inventario.sistemaDeInventario.Inventory.ServiceTest;
import com.inventario.sistemaDeInventario.Exception.InsufficientStockException;
import com.inventario.sistemaDeInventario.Exception.StackNotFoundException;
import com.inventario.sistemaDeInventario.Inventory.DTO.Request.StockMovementRequest;
import com.inventario.sistemaDeInventario.Inventory.DTO.Response.StockMovementResponse;
import com.inventario.sistemaDeInventario.Inventory.Model.*;
import com.inventario.sistemaDeInventario.Inventory.Repository.ItemStackRepository;
import com.inventario.sistemaDeInventario.Inventory.Repository.StockMovementRepository;
import com.inventario.sistemaDeInventario.Inventory.Service.StockMovementService;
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
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import static org.mockito.Mockito.*;
import static org.junit.jupiter.api.Assertions.*;

@ExtendWith(MockitoExtension.class)
public class StockMovementServiceTest {

    @Mock
    private ItemStackRepository itemStackRepository;

    @Mock
    private StockMovementRepository stockMovementRepository;

    @InjectMocks
    private StockMovementService service;

    private StockMovementRequest request;

    private ItemStack itemStack;

    @BeforeEach
    void setUpGlobal(){
        // Request que simula la salida de stock
        request = new StockMovementRequest();
        request.setQuantity(5);
        request.setDescription("descripcion1");
        request.setStackId(1L);

        // Creamos un ItemStack con cantidad inicial
        itemStack = new ItemStack();
        itemStack.setQuantity(20);
        itemStack.setId(1L);
    }

    @Nested
    @DisplayName("registerOutgoingMovement()")
    class RegisterOutgoingMovementTests {

        @Test
        @DisplayName("Happy Path: registrar un movimiento de salida (OUT) correctamente")
        void registerOutgoingMovement_success() {
            // ARRANGE

            // Slot asociado al ItemStack
            InventorySlot slot = new InventorySlot();
            slot.setSlotIndex(0);
            slot.setItemStack(itemStack);
            itemStack.setSlot(slot);

            // Item al que pertenece el stack
            Item item = new Item();
            item.setName("item1");
            item.setItemStack(List.of(itemStack));
            itemStack.setItem(item);

            // Tipo de movimiento (venta)
            MovementType type = MovementType.SALE;

            // Movimiento esperado (referencia conceptual del test)
            StockMovement movement = StockMovement.builder()
                    .itemStack(itemStack)
                    .quantity(request.getQuantity())
                    .type(type)
                    .direction(MovementDirection.OUT)
                    .description(request.getDescription())
                    .timestamp(LocalDateTime.now())
                    .build();

            // Mock del repositorio: el stack existe
            when(itemStackRepository.findById(itemStack.getId()))
                    .thenReturn(Optional.of(itemStack));

            // Mock del save: devuelve el mismo objeto que recibe
            when(stockMovementRepository.save(any(StockMovement.class)))
                    .thenAnswer(invocation -> invocation.getArgument(0));

            // ACT
            // Ejecutamos el método bajo test
            StockMovementResponse res = service.registerOutgoingMovement(request, type);

            // ASSERT
            // Verificamos que la cantidad del stack se haya reducido
            assertEquals(15, itemStack.getQuantity());

            // Verificamos la respuesta devuelta al cliente
            assertEquals("descripcion1", res.getDescription());
            assertEquals("SALE", res.getType());

            // Capturamos el movimiento guardado en base de datos
            ArgumentCaptor<StockMovement> captor =
                    ArgumentCaptor.forClass(StockMovement.class);

            verify(stockMovementRepository).save(captor.capture());

            StockMovement savedMovement = captor.getValue();

            // Validamos los datos del movimiento persistido
            assertEquals(MovementDirection.OUT, savedMovement.getDirection());
            assertEquals(MovementType.SALE, savedMovement.getType());
            assertEquals(5, savedMovement.getQuantity());
            assertEquals("descripcion1", savedMovement.getDescription());
            assertEquals(itemStack, savedMovement.getItemStack());
        }

        @Test
        @DisplayName("Error Path: el ItemStack no existe")
        void registerOutgoingMovement_stackNotFound() {
            // ARRANGE

            // Simulamos que el repositorio no encuentra el ItemStack
            when(itemStackRepository.findById(request.getStackId()))
                    .thenReturn(Optional.empty());

            // ACT & ASSERT
            // Se espera que el servicio lance la excepción correspondiente
            assertThrows(
                    StackNotFoundException.class,
                    () -> service.registerOutgoingMovement(request, MovementType.SALE)
            );

            // VERIFY
            // Verificamos que no se haya intentado persistir ningún cambio
            verify(itemStackRepository, never()).save(any(ItemStack.class));
        }

        @Test
        @DisplayName("Error Path: stock insuficiente para realizar la salida")
        void registerOutgoingMovement_insufficientStock() {
            // ARRANGE

            // ItemStack con stock insuficiente
            itemStack.setQuantity(3);

            // Simulamos que el stack existe en el repositorio
            when(itemStackRepository.findById(request.getStackId()))
                    .thenReturn(Optional.of(itemStack));

            // ACT & ASSERT
            // Se espera que el servicio lance la excepción por stock insuficiente
            assertThrows(
                    InsufficientStockException.class,
                    () -> service.registerOutgoingMovement(request, MovementType.SALE)
            );

            // VERIFY
            // Verificamos que no se haya intentado guardar ningún cambio
            verify(itemStackRepository, never()).save(any(ItemStack.class));
        }
    }

    @Nested
    @DisplayName("registerIncomingMovement()")
    class RegisterIncomingMovementTests {

        @Test
        @DisplayName("Happy Path: registrar un movimiento de entrada (IN) correctamente")
        void registerIncomingMovement_success() {
            // ARRANGE

            // Slot asociado al ItemStack
            InventorySlot slot = new InventorySlot();
            slot.setSlotIndex(0);
            slot.setItemStack(itemStack);
            itemStack.setSlot(slot);

            // Item al que pertenece el stack
            Item item = new Item();
            item.setName("item1");
            item.setItemStack(List.of(itemStack));
            itemStack.setItem(item);

            // Tipo de movimiento (ej. ingreso por compra, ajuste, etc.)
            MovementType type = MovementType.SALE;

            // Mock del repositorio: el stack existe
            when(itemStackRepository.findById(itemStack.getId()))
                    .thenReturn(Optional.of(itemStack));

            // Mock del save: devuelve el mismo movimiento que recibe
            when(stockMovementRepository.save(any(StockMovement.class)))
                    .thenAnswer(invocation -> invocation.getArgument(0));

            // ACT
            // Ejecutamos el método bajo test
            StockMovementResponse res = service.registerIncomingMovement(request, type);

            // ASSERT
            // Verificamos que la cantidad del stack haya aumentado
            assertEquals(25, itemStack.getQuantity());

            // Verificamos la respuesta devuelta al cliente
            assertEquals("descripcion1", res.getDescription());
            assertEquals("SALE", res.getType());

            // Capturamos el movimiento guardado
            ArgumentCaptor<StockMovement> captor =
                    ArgumentCaptor.forClass(StockMovement.class);

            verify(stockMovementRepository).save(captor.capture());

            StockMovement savedMovement = captor.getValue();

            // Validamos los datos del movimiento persistido
            assertEquals(MovementDirection.IN, savedMovement.getDirection());
            assertEquals(MovementType.SALE, savedMovement.getType());
            assertEquals(5, savedMovement.getQuantity());
            assertEquals("descripcion1", savedMovement.getDescription());
            assertEquals(itemStack, savedMovement.getItemStack());
        }

        @Test
        @DisplayName("Error Path: el ItemStack no existe")
        void registerIncomingMovement_stackNotFound() {
            // ARRANGE

            // Simulamos que el repositorio no encuentra el ItemStack
            when(itemStackRepository.findById(request.getStackId()))
                    .thenReturn(Optional.empty());

            // ACT & ASSERT
            // Se espera que el servicio lance la excepción correspondiente
            assertThrows(
                    StackNotFoundException.class,
                    () -> service.registerIncomingMovement(request, MovementType.SALE)
            );

            // VERIFY
            // Verificamos que no se haya intentado persistir ningún cambio
            verify(itemStackRepository, never()).save(any(ItemStack.class));
        }
    }

    @Nested
    @DisplayName("getStackHistory()")
    class GetStackHistoryTests {

        @Test
        @DisplayName("Happy Path: obtener el historial de movimientos paginado de un ItemStack")
        void getStackHistory_success() {
            // ARRANGE

            // Id del stack y configuración de paginación
            Pageable pageable = PageRequest.of(0, 10);

            // Item asociado al stack
            Item item = new Item();
            item.setName("item1");
            item.setItemStack(List.of(itemStack));
            itemStack.setItem(item);

            // Slot asociado al stack
            InventorySlot slot = new InventorySlot();
            slot.setSlotIndex(0);
            slot.setItemStack(itemStack);
            itemStack.setSlot(slot);

            // Movimiento de stock de ejemplo
            StockMovement movement = StockMovement.builder()
                    .id(1L)
                    .itemStack(itemStack)
                    .quantity(5)
                    .type(MovementType.SALE)
                    .direction(MovementDirection.OUT)
                    .description("venta")
                    .timestamp(LocalDateTime.now())
                    .build();

            // Página simulada con un único movimiento
            Page<StockMovement> page =
                    new PageImpl<>(List.of(movement), pageable, 1);

            // Mock: el stack existe
            when(itemStackRepository.findById(itemStack.getId()))
                    .thenReturn(Optional.of(itemStack));

            // Mock: historial de movimientos ordenado por fecha descendente
            when(stockMovementRepository
                    .findByItemStackIdOrderByTimestampDesc(itemStack.getId(), pageable))
                    .thenReturn(page);

            // ACT
            // Ejecutamos el método bajo test
            Page<StockMovementResponse> result =
                    service.getStackHistory(itemStack.getId(), pageable);

            // ASSERT
            // Verificamos la cantidad total de elementos
            assertEquals(1, result.getTotalElements());

            // Validamos el contenido mapeado de la respuesta
            StockMovementResponse response = result.getContent().get(0);

            assertEquals(5, response.getQuantity());
            assertEquals("venta", response.getDescription());
            assertEquals("SALE", response.getType());

            // VERIFY
            // Verificamos que se hayan llamado los repositorios correctos
            verify(itemStackRepository).findById(itemStack.getId());
            verify(stockMovementRepository)
                    .findByItemStackIdOrderByTimestampDesc(itemStack.getId(), pageable);
        }

        @Test
        @DisplayName("Error Path: el ItemStack no existe")
        void getStackHistory_stackNotFound() {
            // ARRANGE
            // Pageable mockeado (no se llega a usar porque falla antes)
            Pageable pageable = mock(Pageable.class);

            // Simulamos que el ItemStack no existe
            when(itemStackRepository.findById(1L))
                    .thenReturn(Optional.empty());

            // ACT & ASSERT
            // Se espera que el servicio lance la excepción correspondiente
            assertThrows(
                    StackNotFoundException.class,
                    () -> service.getStackHistory(1L, pageable)
            );
        }
    }


}
