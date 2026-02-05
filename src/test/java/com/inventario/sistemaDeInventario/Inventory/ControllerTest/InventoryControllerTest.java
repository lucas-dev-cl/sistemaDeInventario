package com.inventario.sistemaDeInventario.Inventory.ControllerTest;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.inventario.sistemaDeInventario.Config.TestConfig;
import com.inventario.sistemaDeInventario.Inventory.DTO.Request.InventoryDTO;
import com.inventario.sistemaDeInventario.Inventory.Model.Inventory;
import com.inventario.sistemaDeInventario.Inventory.Model.InventorySlot;
import com.inventario.sistemaDeInventario.Inventory.Model.Item;
import com.inventario.sistemaDeInventario.Inventory.Model.ItemStack;
import com.inventario.sistemaDeInventario.Inventory.Repository.InventoryRepository;
import com.inventario.sistemaDeInventario.Inventory.Repository.InventorySlotRepository;
import com.inventario.sistemaDeInventario.Inventory.Repository.ItemRepository;
import com.inventario.sistemaDeInventario.Inventory.Repository.ItemStackRepository;
import com.inventario.sistemaDeInventario.Plan.Model.PlanEntity;
import com.inventario.sistemaDeInventario.Plan.Repository.PlanRepository;
import com.inventario.sistemaDeInventario.User.Model.RoleEntity;
import com.inventario.sistemaDeInventario.User.Model.UserEntity;
import com.inventario.sistemaDeInventario.User.Repository.RoleRepository;
import com.inventario.sistemaDeInventario.User.Repository.UserRepository;
import jakarta.transaction.Transactional;
import org.hamcrest.Matchers;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.test.context.support.TestExecutionEvent;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.security.test.context.support.WithUserDetails;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc // probás el endpoint real sin levantar Tomcat
@Transactional
@ActiveProfiles("test")
@Import(TestConfig.class) // ← Importas la configuración
public class InventoryControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private InventoryRepository inventoryRepository;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private InventorySlotRepository inventorySlotRepository;

    @Autowired
    private ItemStackRepository itemStackRepository;

    @Autowired
    private ItemRepository itemRepository;

    @Autowired
    private RoleRepository roleRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @Autowired
    private PlanRepository planRepository;

    @Autowired
    private ObjectMapper objectMapper;

    // Variables de instancia
    private PlanEntity plan;
    private UserEntity user;
    private Inventory inventory;
    private InventorySlot slot;
    private ItemStack itemStack;
    private Item item;

    @BeforeEach
    void setup(){
        // obtenemos los datos del data.sql
        plan = planRepository.findByName("BASIC")
                .orElseThrow(() -> new RuntimeException("Plan no encontrado en data.sql"));

        user = userRepository.findByUsername("usuario1")
                .orElseThrow(() -> new RuntimeException("Usuario no encontrado en data.sql"));

        inventory = inventoryRepository.findById(1L)
                .orElseThrow(() -> new RuntimeException("Inventario no encontrado en data.sql"));

        slot = inventorySlotRepository.findById(1L)
                .orElseThrow(() -> new RuntimeException("Slot no encontrado en data.sql"));

        itemStack = itemStackRepository.findById(1L)
                .orElseThrow(() -> new RuntimeException("ItemStack no encontrado en data.sql"));

        item = itemRepository.findById(1L)
                .orElseThrow(() -> new RuntimeException("Item no encontrado en data.sql"));
    }

    @Test
    @WithUserDetails(
            value = "usuario1",
            userDetailsServiceBeanName = "userDetailsServiceImpl",
            setupBefore = TestExecutionEvent.TEST_EXECUTION
    )
    void user_can_create_inventory() throws Exception {
        InventoryDTO dto = new InventoryDTO();
        dto.setMaxSlots(12);
        dto.setName("inventario3");

        mockMvc.perform(post("/inventory/create")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(dto)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.message")
                        .value("El inventario para el usuario usuario1 ha sido creado"));
    }

    @Test
    @WithUserDetails(
            value = "usuario1",
            userDetailsServiceBeanName = "userDetailsServiceImpl",
            setupBefore = TestExecutionEvent.TEST_EXECUTION
    )
    void user_can_get_inventories() throws Exception{
        mockMvc.perform(get("/inventory/")
                .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$").isArray())
                .andExpect(jsonPath("$[0].name").exists());
    }

    @Test
    @WithUserDetails(
            value = "usuario1",
            userDetailsServiceBeanName = "userDetailsServiceImpl",
            setupBefore = TestExecutionEvent.TEST_EXECUTION
    )
    void user_can_get_inventories_byName() throws Exception{
        mockMvc.perform(get("/inventory/search?name=invent")
                        .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$").isArray())
                .andExpect(jsonPath("$.length()").value(Matchers.greaterThan(0)));
    }

    @Test
    @WithMockUser(roles = {"ADMIN"})
    void admin_can_delete_inventory() throws Exception{
        mockMvc.perform(delete("/inventory/del/1"))
                .andExpect(status().isNoContent());
    }

    @Test
    @WithUserDetails(
            value = "usuario1",
            userDetailsServiceBeanName = "userDetailsServiceImpl",
            setupBefore = TestExecutionEvent.TEST_EXECUTION
    )
    void user_can_edit_inventoryName() throws Exception{
        InventoryDTO dto = new InventoryDTO();
        dto.setMaxSlots(12);
        dto.setName("inventarioEditado");

        mockMvc.perform(patch("/inventory/edit/{inventoryId}", inventory.getId())
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(dto)))
                .andExpect(jsonPath("$.message").value("El inventario ha sido actualizado"));
    }
}
