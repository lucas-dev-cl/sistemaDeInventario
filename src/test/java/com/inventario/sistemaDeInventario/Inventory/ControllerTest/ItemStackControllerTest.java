package com.inventario.sistemaDeInventario.Inventory.ControllerTest;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.inventario.sistemaDeInventario.Config.TestConfig;
import com.inventario.sistemaDeInventario.Inventory.DTO.Request.ItemStackDTO;
import com.inventario.sistemaDeInventario.Inventory.Model.*;
import com.inventario.sistemaDeInventario.Inventory.Repository.InventoryRepository;
import com.inventario.sistemaDeInventario.Inventory.Repository.InventorySlotRepository;
import com.inventario.sistemaDeInventario.Inventory.Repository.ItemRepository;
import com.inventario.sistemaDeInventario.Inventory.Repository.ItemStackRepository;
import com.inventario.sistemaDeInventario.User.Model.UserEntity;
import com.inventario.sistemaDeInventario.User.Repository.UserRepository;
import jakarta.transaction.Transactional;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.security.test.context.support.TestExecutionEvent;
import org.springframework.security.test.context.support.WithUserDetails;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@ActiveProfiles("test")
@AutoConfigureMockMvc
@Transactional
@Import(TestConfig.class)
public class ItemStackControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private ItemRepository itemRepository;

    @Autowired
    private InventoryRepository inventoryRepository;

    @Autowired
    private ItemStackRepository itemStackRepository;

    @Autowired
    private InventorySlotRepository inventorySlotRepository;

    @Autowired
    private ObjectMapper objectMapper;

    // Variables de instancia
    private UserEntity user;
    private Inventory inventory;
    private InventorySlot slot;
    private ItemStack itemStack;
    private Item item;

    @BeforeEach
    void setUp() {
        // obtenemos los datos del data.sql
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
    void createItemStackTest() throws Exception{
        ItemStackDTO dto = new ItemStackDTO();
        dto.setItemName("item2");
        dto.setQuantity(30);
        dto.setInventoryName("inventario1");

        mockMvc.perform(post("/stack/create")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(dto)))
                .andExpect(status().isCreated());
    }

    @Test
    @WithUserDetails(
            value = "usuario1",
            userDetailsServiceBeanName = "userDetailsServiceImpl",
            setupBefore = TestExecutionEvent.TEST_EXECUTION
    )
    void removeItemTest() throws Exception {
        mockMvc.perform(delete("/stack/del/{inventoryId}/{stackId}",
                        inventory.getId(), itemStack.getId()))
                .andExpect(status().isNoContent());
    }

    @Test
    @WithUserDetails(
            value = "usuario1",
            userDetailsServiceBeanName = "userDetailsServiceImpl",
            setupBefore = TestExecutionEvent.TEST_EXECUTION
    )
    void emptySlotTest() throws Exception{
        mockMvc.perform(delete("/stack/empty/{inventoryId}/{inventorySlotId}",
                        inventory.getId(), itemStack.getId()))
                .andExpect(status().isNoContent());
    }

    @Test
    @WithUserDetails(
            value = "usuario1",
            userDetailsServiceBeanName = "userDetailsServiceImpl",
            setupBefore = TestExecutionEvent.TEST_EXECUTION
    )
    void getSlotTest() throws Exception{
        mockMvc.perform(get("/stack/{inventoryId}", inventory.getId())
                .contentType(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$.content").isArray())
                .andExpect(jsonPath("$.content[0]").exists());
    }

}
