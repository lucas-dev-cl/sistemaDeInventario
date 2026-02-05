package com.inventario.sistemaDeInventario.Inventory.ControllerTest;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.inventario.sistemaDeInventario.Config.TestConfig;
import com.inventario.sistemaDeInventario.Inventory.DTO.Request.ItemDTO;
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

import java.math.BigDecimal;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc // probás el endpoint real sin levantar Tomcat
@Transactional
@ActiveProfiles("test")
@Import(TestConfig.class)
public class ItemControllerTest {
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
    void createItemTest() throws Exception{
        ItemDTO dto = new ItemDTO();
        dto.setName("item3");
        dto.setDescription("desc");
        dto.setPrice(BigDecimal.valueOf(100));
        dto.setCategory(CategoryEnum.BEBIDA);
        dto.setStackeable(true);
        dto.setMaxStackSize(10);

        mockMvc.perform(post("/item/create")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(dto)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.message")
                        .value("El item item3 ha sido creado"));

    }
    @Test
    @WithUserDetails(
            value = "usuario1",
            userDetailsServiceBeanName = "userDetailsServiceImpl",
            setupBefore = TestExecutionEvent.TEST_EXECUTION
    )
    void getUserItemsTest() throws Exception{
        mockMvc.perform(get("/item/")
                        .contentType(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$.content").exists())
                .andExpect(jsonPath("$.content").isArray())
                .andExpect(jsonPath("$.content[0].name").value("item1"));

    }

    @Test
    @WithUserDetails(
            value = "usuario1",
            userDetailsServiceBeanName = "userDetailsServiceImpl",
            setupBefore = TestExecutionEvent.TEST_EXECUTION
    )
    void getUserItemsByNameTest() throws Exception{
        mockMvc.perform(get("/item/search?name=it")
                        .contentType(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$.content").exists())
                .andExpect(jsonPath("$.content.length()").value(2));
    }

    @Test
    @WithUserDetails(
            value = "usuario1",
            userDetailsServiceBeanName = "userDetailsServiceImpl",
            setupBefore = TestExecutionEvent.TEST_EXECUTION
    )
    void deleteItemTest() throws Exception{
        Item item = itemRepository.findByName("item1").orElseThrow();

        mockMvc.perform(delete("/item/del/" + item.getId()))
                .andExpect(status().isNoContent());
    }


}
