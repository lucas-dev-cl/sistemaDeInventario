-- Roles
INSERT INTO roles (role_name)
VALUES ('ROLE_ADMIN');

INSERT INTO roles (role_name)
VALUES ('ROLE_USER');

-- Plan
INSERT INTO plan (name, max_inventories, price, active)
VALUES ('BASIC', 10, 200.00, true);

-- Usuarios de prueba
INSERT INTO users (username, password, enabled, plan_id)
VALUES ('usuario1', '$2a$10$dummyHashedPassword', true, 1);

-- Inventarios
INSERT INTO inventory (name, owner_id, max_slots)
VALUES ('inventario1', 1, 20);

INSERT INTO inventory (name, owner_id, max_slots)
VALUES ('inventario2', 1, 10);

-- Items
INSERT INTO item (name, max_stack_size, user_id, stackeable)
VALUES ('item1', 30, 1, true);

INSERT INTO item (name, max_stack_size, user_id, stackeable)
VALUES ('item2', 30, 1, true);

-- Slots
INSERT INTO inventory_slot (inventory_id, slot_index)
VALUES (1, 0);

INSERT INTO inventory_slot (inventory_id, slot_index)
VALUES (1, 1);

-- Stacks
INSERT INTO item_stack (item_id, slot_id, quantity)
VALUES (1, 1, 20);