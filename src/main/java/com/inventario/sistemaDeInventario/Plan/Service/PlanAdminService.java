package com.inventario.sistemaDeInventario.Plan.Service;

import com.inventario.sistemaDeInventario.Exception.PlanAlreadyActiveException;
import com.inventario.sistemaDeInventario.Exception.PlanNotFoundException;
import com.inventario.sistemaDeInventario.Exception.UserNotFoundException;
import com.inventario.sistemaDeInventario.Plan.DTO.Request.PlanStatusDTO;
import com.inventario.sistemaDeInventario.Plan.DTO.Request.UpdatePlanDTO;
import com.inventario.sistemaDeInventario.Plan.DTO.Response.PlanResponse;
import com.inventario.sistemaDeInventario.Plan.Model.PlanEntity;
import com.inventario.sistemaDeInventario.Plan.Repository.PlanRepository;
import com.inventario.sistemaDeInventario.User.Model.UserEntity;
import com.inventario.sistemaDeInventario.User.Repository.UserRepository;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class PlanAdminService {

    private final PlanRepository planRepository;
    private final UserRepository userRepository;

    /**
     * ADMIN: Actualiza un plan existente.
     *
     * <p>Busca el plan por su ID y actualiza sus campos de nombre, cantidad máxima
     * de inventarios y precio. Requiere que el plan exista.</p>
     *
     * @param planId ID del plan a actualizar.
     * @param dto Datos con los valores actualizados del plan.
     * @return {@link PlanResponse} con los datos del plan actualizado.
     * @throws PlanNotFoundException si no se encuentra un plan con el ID especificado.
     */
    @Transactional
    public PlanResponse updatePlan(Long planId, UpdatePlanDTO dto) {
        PlanEntity plan = planRepository.findById(planId)
                .orElseThrow(() -> new PlanNotFoundException("Plan no encontrado"));

        plan.setName(dto.getName());
        plan.setMaxInventories(dto.getMaxInventories());
        plan.setPrice(dto.getPrice());

        planRepository.save(plan);

        return mapToDTO(plan);
    }

    /**
     * ADMIN: Activa o desactiva un plan.
     *
     * <p>Permite cambiar el estado activo/inactivo de un plan existente.</p>
     *
     * @param planId ID del plan a modificar.
     * @param dto Contiene el estado deseado (activo o inactivo).
     * @throws PlanNotFoundException si no se encuentra un plan con el ID especificado.
     */
    @Transactional
    public void togglePlanStatus(Long planId, PlanStatusDTO dto) {
        PlanEntity plan = planRepository.findById(planId)
                .orElseThrow(() -> new PlanNotFoundException("Plan no encontrado"));

        plan.setActive(dto.getActive());
        planRepository.save(plan);
    }

    /**
     * ADMIN: Obtiene todos los planes del sistema.
     *
     * <p>Devuelve todos los planes, tanto activos como inactivos, mapeados a DTOs de respuesta.</p>
     *
     * @return lista de {@link PlanResponse} con todos los planes del sistema.
     */
    public List<PlanResponse> getAllPlans() {
        return planRepository.findAll()
                .stream()
                .map(this::mapToDTO)
                .toList();
    }

    /**
     * ADMIN: Asigna manualmente un plan a un usuario.
     *
     * <p>Permite establecer un plan específico a un usuario existente.
     * Requiere que tanto el usuario como el plan existan.</p>
     *
     * @param userId ID del usuario al que se asignará el plan.
     * @param planId ID del plan que se asignará al usuario.
     * @throws UserNotFoundException si no se encuentra un usuario con el ID especificado.
     * @throws PlanNotFoundException si no se encuentra un plan con el ID especificado.
     */
    @Transactional
    public void assignPlanToUser(Long userId, Long planId) {
        UserEntity user = userRepository.findById(userId)
                .orElseThrow(() -> new UserNotFoundException("usuario", "id", userId));

        PlanEntity plan = planRepository.findById(planId)
                .orElseThrow(() -> new PlanNotFoundException("Plan no encontrado"));

        if(plan.getName().equals(user.getPlan().getName())){
            throw new PlanAlreadyActiveException("El usuario ya tiene este plan activo");
        }

        user.setPlan(plan);
        userRepository.save(user);
    }



    /**
     *  METODOS PRIVADOS
     */

    /**
     * Metodo privado para mapear PlanEntity a PlanResponse
     *
     * @param plan entidad para mapear
     * @return retorna response {@link PlanResponse}
     */

    private PlanResponse mapToDTO(PlanEntity plan) {
        int totalUsers = planRepository.countUsersByPlanId(plan.getId());

        return PlanResponse.builder()
                .id(plan.getId())
                .name(plan.getName())
                .maxInventories(plan.getMaxInventories())
                .price(plan.getPrice())
                .active(plan.getActive())
                .totalUsers(totalUsers)
                .build();
    }
}
