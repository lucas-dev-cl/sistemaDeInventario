package com.inventario.sistemaDeInventario.Plan.ServiceTest;

import com.inventario.sistemaDeInventario.Exception.PlanNotFoundException;
import com.inventario.sistemaDeInventario.Plan.DTO.Request.PlanStatusDTO;
import com.inventario.sistemaDeInventario.Plan.DTO.Request.UpdatePlanDTO;
import com.inventario.sistemaDeInventario.Plan.DTO.Response.PlanResponse;
import com.inventario.sistemaDeInventario.Plan.Model.PlanEntity;
import com.inventario.sistemaDeInventario.Plan.Repository.PlanRepository;
import com.inventario.sistemaDeInventario.Plan.Service.PlanAdminService;
import com.inventario.sistemaDeInventario.User.Model.UserEntity;
import com.inventario.sistemaDeInventario.User.Repository.UserRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import static org.mockito.Mockito.*;
import static org.junit.jupiter.api.Assertions.*;

@ExtendWith(MockitoExtension.class)
public class PlanAdminServiceTest {

    @Mock
    private PlanRepository planRepository;

    @Mock
    private UserRepository userRepository;

    @InjectMocks
    private PlanAdminService service;

    @Nested
    @DisplayName("updatePlan()")
    class UpdatePlanTests {

        private UpdatePlanDTO dto;
        private PlanEntity plan;

        @BeforeEach
        void setUp(){
            // Creamos dto de prueba
            dto = new UpdatePlanDTO();
            dto.setPrice(new BigDecimal("200.00"));
            dto.setName("plan1");
            dto.setMaxInventories(12);

            // Creamos plan de prueba
            plan = new PlanEntity();
            plan.setId(1L);
            plan.setName(dto.getName());
            plan.setPrice(dto.getPrice());
            plan.setMaxInventories(dto.getMaxInventories());
        }

        @Test
        @DisplayName("Happy Path: actualizar un plan existente correctamente")
        void updatePlan_success() {
            // ARRANGE

            // Mock: el plan existe
            when(planRepository.findById(plan.getId()))
                    .thenReturn(Optional.of(plan));

            // ACT
            // Ejecutamos el método bajo test
            PlanResponse res = service.updatePlan(plan.getId(), dto);

            // ASSERT
            // Verificamos que el plan se haya guardado
            verify(planRepository).save(plan);
            verify(planRepository).findById(1L);

            // Validamos los datos devueltos en la respuesta
            assertEquals(dto.getName(), res.getName());
            assertEquals(dto.getPrice(), res.getPrice());
            assertEquals(dto.getMaxInventories(), res.getMaxInventories());
        }

        @Test
        @DisplayName("Error Path: el plan no existe")
        void updatePlan_planNotFound() {
            // ARRANGE

            // Simulamos que el repositorio no encuentra el plan
            when(planRepository.findById(plan.getId()))
                    .thenReturn(Optional.empty());

            // ACT & ASSERT
            // Se espera que el servicio lance la excepción correspondiente
            assertThrows(
                    PlanNotFoundException.class,
                    () -> service.updatePlan(1L, dto)
            );

            // VERIFY
            // Verificamos que no se haya intentado guardar ningún cambio
            verify(planRepository, never()).save(plan);
        }
    }

    @Nested
    @DisplayName("togglePlanStatus()")
    class TogglePlanStatusTests {

        private PlanStatusDTO dto;
        private PlanEntity plan;

        @BeforeEach
        void setUp(){
            // Creamos dto de prueba
            dto = new PlanStatusDTO();
            dto.setActive(false);

            // Creamos plan
            plan = new PlanEntity();
            plan.setId(1L);
            plan.setActive(true);
        }

        @Test
        @DisplayName("Happy Path: cambiar el estado de un plan existente correctamente")
        void togglePlanStatus_success() {
            // ARRANGE

            // Mock: el plan existe en base de datos
            when(planRepository.findById(plan.getId()))
                    .thenReturn(Optional.of(plan));

            // ACT
            // Ejecutamos el método bajo test
            service.togglePlanStatus(plan.getId(), dto);

            // ASSERT
            // Verificamos que el plan se haya guardado con el nuevo estado
            verify(planRepository).save(plan);
            assertFalse(plan.getActive());
        }

        @Test
        @DisplayName("Error Path: el plan no existe")
        void togglePlanStatus_planNotFound() {
            // ARRANGE

            // Simulamos que el repositorio no encuentra el plan
            when(planRepository.findById(plan.getId()))
                    .thenReturn(Optional.empty());

            // ACT & ASSERT
            // Se espera que el servicio lance la excepción correspondiente
            assertThrows(
                    PlanNotFoundException.class,
                    () -> service.togglePlanStatus(1L, dto)
            );

            // VERIFY
            // Verificamos que no se haya intentado guardar ningún cambio
            verify(planRepository, never()).save(plan);
        }
    }

    /**
     * Testea la obtención de todos los planes.
     * Verifica que los planes se recuperen correctamente
     * y se mapeen a PlanResponse.
     */
    @Test
    void getAllPlansTest() {

        // ARRANGE
        // Plan de ejemplo existente en base de datos
        PlanEntity plan = new PlanEntity();
        plan.setName("plan1");
        plan.setId(1L);

        // Lista simulada de planes
        List<PlanEntity> plans = new ArrayList<>();
        plans.add(plan);

        // Mock del repositorio
        when(planRepository.findAll())
                .thenReturn(plans);

        // ACT
        // Ejecutamos el método bajo test
        List<PlanResponse> res = service.getAllPlans();

        // ASSERT
        // Verificamos la cantidad de planes devueltos
        assertEquals(1, res.size());

        // Validamos el mapeo de la entidad a la respuesta
        assertEquals("plan1", res.get(0).getName());
        assertEquals(1L, res.get(0).getId());
    }

    /**
     * Testea la asignación de un plan a un usuario.
     * Verifica que el usuario quede asociado correctamente
     * al plan seleccionado.
     */
    @Test
    void assignPlanToUserTest() {

        // ARRANGE
        // Usuario existente
        UserEntity user = new UserEntity();
        user.setId(1L);

        // Plan existente
        PlanEntity plan = new PlanEntity();
        plan.setId(1L);
        plan.setName("basic");
        plan.setUsers(List.of(user));

        // Asociación inicial
        user.setPlan(plan);

        // Mock: el plan y el usuario existen
        when(planRepository.findById(plan.getId()))
                .thenReturn(Optional.of(plan));

        when(userRepository.findById(user.getId()))
                .thenReturn(Optional.of(user));

        // ACT
        // Ejecutamos el método bajo test
        service.assignPlanToUser(user.getId(), plan.getId());

        // ASSERT
        // Capturamos el usuario guardado
        ArgumentCaptor<UserEntity> captor = ArgumentCaptor.forClass(UserEntity.class);

        verify(userRepository).save(captor.capture());

        UserEntity userCaptured = captor.getValue();

        // Verificamos que el usuario tenga asignado el plan correcto
        assertEquals("basic", userCaptured.getPlan().getName());
    }

}
