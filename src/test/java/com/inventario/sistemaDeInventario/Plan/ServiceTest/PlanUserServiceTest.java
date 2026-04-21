package com.inventario.sistemaDeInventario.Plan.ServiceTest;

import com.inventario.sistemaDeInventario.Auth.Service.AuthService;
import com.inventario.sistemaDeInventario.Plan.DTO.Response.MyPlanResponse;
import com.inventario.sistemaDeInventario.Plan.DTO.Response.PlanChangeRequestResponse;
import com.inventario.sistemaDeInventario.Plan.DTO.Response.PlanPublicResponse;
import com.inventario.sistemaDeInventario.Plan.Model.PlanEntity;
import com.inventario.sistemaDeInventario.Plan.Repository.PlanRepository;
import com.inventario.sistemaDeInventario.Plan.Service.PlanUserService;
import com.inventario.sistemaDeInventario.User.Model.UserEntity;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.core.userdetails.UserDetails;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

import static org.mockito.Mockito.*;
import static org.junit.jupiter.api.Assertions.*;

@ExtendWith(MockitoExtension.class)
public class PlanUserServiceTest {

    @Mock
    private PlanRepository planRepository;

    @Mock
    private AuthService authService;

    @InjectMocks
    private PlanUserService service;

    // Variables comunes a todos los tests
    protected UserDetails userDetails;
    protected UserEntity user;

    @BeforeEach
    void setUpGlobal(){
        // Creamos el usuario y UserDetails común a todos los tests
        userDetails = mock(UserDetails.class);

        user = new UserEntity();
        user.setUsername("usuario1");
    }

    @Test
    @DisplayName("Devuelve solo los planes activos correctamente mapeados")
    void returnsOnlyActivePlans() {
        // ARRANGE
        PlanEntity plan = new PlanEntity();
        plan.setName("basic");
        plan.setMaxInventories(12);

        List<PlanEntity> planEntities = List.of(plan);

        when(planRepository.findByActiveTrue()).thenReturn(planEntities);

        // ACT
        List<PlanPublicResponse> res = service.getAvailablePlans();

        // ASSERT
        assertEquals(1, res.size());
        assertEquals(plan.getName(), res.get(0).getName());
        assertEquals(12, res.get(0).getMaxInventories());
    }

    @Nested
    @DisplayName("getMyPlan")
    class GetMyPlan {

        private PlanEntity plan;

        @BeforeEach
        void setUp(){
            // Plan asociado al usuario
            plan = new PlanEntity();
            plan.setName("basic");
            plan.setMaxInventories(12);
            plan.setUsers(List.of(user));
        }

        @Test
        @DisplayName("Devuelve el plan del usuario autenticado")
        void returnsUserPlan() {
            // ARRANGE

            user.setPlan(plan); // Asociación usuario → plan

            // Mock del servicio de autenticación
            when(authService.getAuthenticatedUser(userDetails))
                    .thenReturn(user);

            // ACT
            // Ejecutamos el método bajo test
            MyPlanResponse res = service.getMyPlan(userDetails);

            // ASSERT
            // Verificamos los datos del plan devuelto
            assertEquals("basic", res.getPlanName());
            assertEquals(12, res.getMaxInventories());
        }

        @Test
        @DisplayName("Devuelve una respuesta por defecto cuando el usuario no tiene plan")
        void returnsDefaultResponseWhenUserHasNoPlan() {
            // ARRANGE

            // Mock del servicio de autenticación
            when(authService.getAuthenticatedUser(userDetails))
                    .thenReturn(user);

            // ACT
            // Ejecutamos el método bajo test
            MyPlanResponse res = service.getMyPlan(userDetails);

            // ASSERT
            // Verificamos la respuesta por defecto cuando no hay plan
            assertEquals("Sin plan", res.getPlanName());
            assertEquals(0, res.getMaxInventories());
            assertEquals(
                    "No tenés un plan activo. Contactá al administrador para activar tu cuenta.",
                    res.getMessage()
            );
        }
    }

    @Nested
    @DisplayName("requestPlanChange")
    class RequestPlanChangeTests {

        private PlanEntity currentPlan;

        @BeforeEach
        void setUp(){
            // Plan de prueba
            currentPlan = new PlanEntity();
            currentPlan.setName("basic");
            currentPlan.setMaxInventories(12);
            currentPlan.setUsers(List.of(user));

            user.setPlan(currentPlan);
        }

        @Test
        @DisplayName("Devuelve la información del plan actual y del plan solicitado")
        void requestPlanChange_ok() {
            // ARRANGE

            // Plan solicitado por el usuario
            PlanEntity requestedPlan = new PlanEntity();
            requestedPlan.setName("premium");
            requestedPlan.setPrice(new BigDecimal("2000.00"));

            String requestedPlanName = "premium";

            // Mock: el plan solicitado existe y está activo
            when(planRepository.findByNameAndActiveTrue(requestedPlanName))
                    .thenReturn(Optional.of(requestedPlan));

            // Mock: obtenemos el usuario autenticado
            when(authService.getAuthenticatedUser(userDetails))
                    .thenReturn(user);

            // ACT
            // Ejecutamos el método bajo test
            PlanChangeRequestResponse res =
                    service.requestPlanChange(userDetails, requestedPlanName);

            // ASSERT
            // Verificamos la información del cambio de plan
            assertEquals("basic", res.getCurrentPlan());
            assertEquals("premium", res.getRequestedPlan());
            assertEquals(new BigDecimal("2000.00"), res.getRequestedPrice());
        }

        @Test
        @DisplayName("Lanza excepción si el usuario solicita el mismo plan")
        void requestPlanChange_samePlan_throwsException() {
            // ARRANGE

            // El usuario solicita el mismo plan que ya posee
            String requestedPlanName = "basic";

            // Mock: el plan solicitado existe y está activo
            when(planRepository.findByNameAndActiveTrue(requestedPlanName))
                    .thenReturn(Optional.of(currentPlan));

            // Mock: obtenemos el usuario autenticado
            when(authService.getAuthenticatedUser(userDetails))
                    .thenReturn(user);

            // ACT & ASSERT
            // Se espera que se lance una excepción por solicitar el mismo plan
            IllegalArgumentException ex = assertThrows(
                    IllegalArgumentException.class,
                    () -> service.requestPlanChange(userDetails, requestedPlanName)
            );

            // Verificamos el mensaje de error
            assertEquals("Ya tienes este plan activo", ex.getMessage());
        }
    }
}
