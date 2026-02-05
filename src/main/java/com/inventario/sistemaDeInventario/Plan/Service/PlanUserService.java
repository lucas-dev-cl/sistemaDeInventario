package com.inventario.sistemaDeInventario.Plan.Service;

import com.inventario.sistemaDeInventario.Auth.Service.AuthService;
import com.inventario.sistemaDeInventario.Exception.PlanNotFoundException;
import com.inventario.sistemaDeInventario.Plan.DTO.Response.MyPlanResponse;
import com.inventario.sistemaDeInventario.Plan.DTO.Response.PlanChangeRequestResponse;
import com.inventario.sistemaDeInventario.Plan.DTO.Response.PlanPublicResponse;
import com.inventario.sistemaDeInventario.Plan.Model.PlanEntity;
import com.inventario.sistemaDeInventario.Plan.Repository.PlanRepository;
import com.inventario.sistemaDeInventario.User.Model.UserEntity;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class PlanUserService {

    private final PlanRepository planRepository;
    private final AuthService authService;

    /**
     * USUARIO: Ver planes disponibles para suscribirse (solo activos)
     */
    public List<PlanPublicResponse> getAvailablePlans() {
        return planRepository.findByActiveTrue()
                .stream()
                .map(this::mapToPublicResponse)
                .toList();
    }

    /**
     * USUARIO: Ver mi plan actual
     */
    public MyPlanResponse getMyPlan(UserDetails userDetails) {
        UserEntity user = authService.getAuthenticatedUser(userDetails);

        PlanEntity plan = user.getPlan();

        if (plan == null) {
            return MyPlanResponse.noplan();
        }

        return MyPlanResponse.builder()
                .planName(plan.getName())
                .maxInventories(plan.getMaxInventories())
                .currentInventories(user.getUserInventories().size())
                .remainingInventories(plan.getMaxInventories() - user.getUserInventories().size())
                .price(plan.getPrice())
                .build();
    }

    /**
     * USUARIO: Suscribirse a un plan
     */
//    @Transactional
//    public void subscribeToPlan(UserEntity user, String planName) {
//        Plan plan = planRepository.findByNameAndActiveTrue(planName)
//                .orElseThrow(() -> new PlanNotFoundException("Plan no disponible"));
//
//        // Para integrar alguna logica de pago mas adelante
//        // processPayment(user, plan);
//
//        user.setPlan(plan);
//        userRepository.save(user);
//    }

    public PlanChangeRequestResponse requestPlanChange(UserDetails userDetails, String requestedPlanName){
        PlanEntity requestedPlan = planRepository.findByNameAndActiveTrue(requestedPlanName)
                .orElseThrow(() -> new PlanNotFoundException(requestedPlanName));

        UserEntity user = authService.getAuthenticatedUser(userDetails);

        PlanEntity currentPlan = user.getPlan();

        if(currentPlan != null && currentPlan.getName().equals(requestedPlanName)){
            throw new IllegalArgumentException("Ya tienes este plan activo");
        }

        return PlanChangeRequestResponse.builder()
                .message("Para cambiar de plan, contactate conmigo al WhatsApp: +549...")
                .currentPlan(currentPlan != null ? currentPlan.getName() : "Sin plan")
                .requestedPlan(requestedPlanName)
                .requestedPrice(requestedPlan.getPrice())
                .build();
    }

    /**
     * METODOS PRIVADOS
     */

    /**
     * Mapear PlanEntity a PlanPublicResponse
     */
    private PlanPublicResponse mapToPublicResponse(PlanEntity plan) {
        return PlanPublicResponse.builder()
                .name(plan.getName())
                .maxInventories(plan.getMaxInventories())
                .price(plan.getPrice())
                .description(getDescription(plan.getName()))
                .features(getFeatures(plan.getName()))
                .recommended(plan.getName().equals("PREMIUM")) // Destacar el plan PREMIUM
                .build();
    }

    /**
     * Obtener descripción según el nombre del plan
     */
    private String getDescription(String planName) {
        return switch (planName) {
            case "BASIC" -> "Ideal para emprendedores y pequeños negocios";
            case "PREMIUM" -> "Perfecto para negocios en crecimiento";
            case "ENTERPRISE" -> "Sin límites para grandes operaciones";
            default -> "";
        };
    }

    /**
     * Obtener características según el nombre del plan
     */
    private List<String> getFeatures(String planName) {
        return switch (planName) {
            case "BASIC" -> List.of(
                    "Hasta 10 inventarios",
                    "Gestión básica de stock",
                    "Soporte por email"
            );
            case "PREMIUM" -> List.of(
                    "Hasta 50 inventarios",
                    "Reportes avanzados",
                    "Soporte prioritario",
                    "Exportar a Excel/PDF"
            );
            case "ENTERPRISE" -> List.of(
                    "Inventarios ilimitados",
                    "Todas las funcionalidades",
                    "Soporte 24/7",
                    "Personalización",
                    "API dedicada"
            );
            default -> List.of();
        };
    }

}
