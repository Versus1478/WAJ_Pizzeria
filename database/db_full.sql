DROP DATABASE IF EXISTS pizzeria;
CREATE DATABASE pizzeria CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci;
USE pizzeria;

CREATE TABLE `user` (
    id          BIGINT       NOT NULL AUTO_INCREMENT,
    first_name  VARCHAR(128) NOT NULL,
    last_name   VARCHAR(128) NOT NULL,
    email       VARCHAR(255) NOT NULL,
    password    VARCHAR(255) NOT NULL,
    created_at  TIMESTAMP    NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at  TIMESTAMP    NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    PRIMARY KEY (id),
    UNIQUE KEY uk_user_email (email)
) ENGINE = InnoDB;

CREATE TABLE user_profile (
    id           BIGINT       NOT NULL AUTO_INCREMENT,
    user_id      BIGINT       NOT NULL,
    phone        VARCHAR(32)  NOT NULL,
    street       VARCHAR(255) NULL,
    city         VARCHAR(128) NULL,
    postal_code  VARCHAR(10)  NULL,
    created_at   TIMESTAMP    NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at   TIMESTAMP    NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    PRIMARY KEY (id),
    UNIQUE KEY uk_user_profile_user (user_id),
    CONSTRAINT fk_user_profile_user FOREIGN KEY (user_id) REFERENCES `user` (id) ON DELETE CASCADE
) ENGINE = InnoDB;

CREATE TABLE role (
    id    BIGINT      NOT NULL AUTO_INCREMENT,
    name  VARCHAR(64) NOT NULL,
    PRIMARY KEY (id),
    UNIQUE KEY uk_role_name (name)
) ENGINE = InnoDB;

CREATE TABLE user_role (
    user_id  BIGINT NOT NULL,
    role_id  BIGINT NOT NULL,
    PRIMARY KEY (user_id, role_id),
    CONSTRAINT fk_user_role_user FOREIGN KEY (user_id) REFERENCES `user` (id) ON DELETE CASCADE,
    CONSTRAINT fk_user_role_role FOREIGN KEY (role_id) REFERENCES role (id) ON DELETE CASCADE
) ENGINE = InnoDB;

CREATE TABLE pizza (
    id           BIGINT       NOT NULL AUTO_INCREMENT,
    name         VARCHAR(128) NOT NULL,
    slug         VARCHAR(192) NOT NULL,
    description  TEXT         NOT NULL,
    image_url    VARCHAR(512) NULL,
    created_at   TIMESTAMP    NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at   TIMESTAMP    NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    deleted_at   TIMESTAMP    NULL DEFAULT NULL,
    PRIMARY KEY (id),
    UNIQUE KEY uk_pizza_name (name),
    UNIQUE KEY uk_pizza_slug (slug)
) ENGINE = InnoDB;

CREATE TABLE pizza_size (
    id           BIGINT                          NOT NULL AUTO_INCREMENT,
    pizza_id     BIGINT                          NOT NULL,
    size         ENUM ('SMALL', 'MEDIUM', 'LARGE') NOT NULL,
    diameter_cm  SMALLINT                        NOT NULL,
    price        DECIMAL(10, 2)                  NOT NULL,
    created_at   TIMESTAMP                       NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at   TIMESTAMP                       NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    PRIMARY KEY (id),
    UNIQUE KEY uk_pizza_size_pizza_size (pizza_id, size),
    CONSTRAINT fk_pizza_size_pizza FOREIGN KEY (pizza_id) REFERENCES pizza (id) ON DELETE CASCADE,
    CONSTRAINT chk_pizza_size_price CHECK (price > 0),
    CONSTRAINT chk_pizza_size_diameter CHECK (diameter_cm BETWEEN 15 AND 60)
) ENGINE = InnoDB;

CREATE TABLE ingredient (
    id          BIGINT       NOT NULL AUTO_INCREMENT,
    name        VARCHAR(100) NOT NULL,
    vegetarian  BOOLEAN      NOT NULL DEFAULT FALSE,
    vegan       BOOLEAN      NOT NULL DEFAULT FALSE,
    pizza_base  BOOLEAN      NOT NULL DEFAULT FALSE,
    created_at  TIMESTAMP    NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at  TIMESTAMP    NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    PRIMARY KEY (id),
    UNIQUE KEY uk_ingredient_name (name),
    CONSTRAINT chk_ingredient_vegan CHECK (vegan = FALSE OR vegetarian = TRUE)
) ENGINE = InnoDB;

CREATE TABLE pizza_ingredient (
    pizza_id       BIGINT NOT NULL,
    ingredient_id  BIGINT NOT NULL,
    PRIMARY KEY (pizza_id, ingredient_id),
    CONSTRAINT fk_pizza_ingredient_pizza FOREIGN KEY (pizza_id) REFERENCES pizza (id) ON DELETE CASCADE,
    CONSTRAINT fk_pizza_ingredient_ingredient FOREIGN KEY (ingredient_id) REFERENCES ingredient (id) ON DELETE CASCADE
) ENGINE = InnoDB;

CREATE TABLE tag (
    id          BIGINT      NOT NULL AUTO_INCREMENT,
    name        VARCHAR(64) NOT NULL,
    slug        VARCHAR(80) NOT NULL,
    created_at  TIMESTAMP   NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at  TIMESTAMP   NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    PRIMARY KEY (id),
    UNIQUE KEY uk_tag_name (name),
    UNIQUE KEY uk_tag_slug (slug)
) ENGINE = InnoDB;

CREATE TABLE pizza_tag (
    pizza_id  BIGINT NOT NULL,
    tag_id    BIGINT NOT NULL,
    PRIMARY KEY (pizza_id, tag_id),
    CONSTRAINT fk_pizza_tag_pizza FOREIGN KEY (pizza_id) REFERENCES pizza (id) ON DELETE CASCADE,
    CONSTRAINT fk_pizza_tag_tag FOREIGN KEY (tag_id) REFERENCES tag (id) ON DELETE CASCADE
) ENGINE = InnoDB;

CREATE TABLE cart (
    id          BIGINT    NOT NULL AUTO_INCREMENT,
    user_id     BIGINT    NOT NULL,
    created_at  TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at  TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    PRIMARY KEY (id),
    UNIQUE KEY uk_cart_user (user_id),
    CONSTRAINT fk_cart_user FOREIGN KEY (user_id) REFERENCES `user` (id) ON DELETE CASCADE
) ENGINE = InnoDB;

CREATE TABLE cart_item (
    id             BIGINT    NOT NULL AUTO_INCREMENT,
    cart_id        BIGINT    NOT NULL,
    pizza_size_id  BIGINT    NOT NULL,
    quantity       INT       NOT NULL,
    created_at     TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at     TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    PRIMARY KEY (id),
    UNIQUE KEY uk_cart_item_cart_pizza_size (cart_id, pizza_size_id),
    CONSTRAINT fk_cart_item_cart FOREIGN KEY (cart_id) REFERENCES cart (id) ON DELETE CASCADE,
    CONSTRAINT fk_cart_item_pizza_size FOREIGN KEY (pizza_size_id) REFERENCES pizza_size (id) ON DELETE CASCADE,
    CONSTRAINT chk_cart_item_quantity CHECK (quantity BETWEEN 1 AND 20)
) ENGINE = InnoDB;

CREATE TABLE orders (
    id                    BIGINT         NOT NULL AUTO_INCREMENT,
    customer_id           BIGINT         NOT NULL,
    cook_id               BIGINT         NULL,
    courier_id            BIGINT         NULL,
    status                ENUM ('NEW', 'IN_PREPARATION', 'READY', 'DELIVERING', 'DELIVERED', 'CANCELLED') NOT NULL DEFAULT 'NEW',
    customer_first_name   VARCHAR(128)   NOT NULL,
    customer_last_name    VARCHAR(128)   NOT NULL,
    customer_email        VARCHAR(255)   NOT NULL,
    customer_phone        VARCHAR(32)    NOT NULL,
    delivery_street       VARCHAR(255)   NOT NULL,
    delivery_city         VARCHAR(128)   NOT NULL,
    delivery_postal_code  VARCHAR(10)    NOT NULL,
    payment_method        ENUM ('CASH', 'CARD') NOT NULL DEFAULT 'CASH',
    note                  VARCHAR(500)   NULL,
    subtotal              DECIMAL(10, 2) NOT NULL,
    discount_amount       DECIMAL(10, 2) NOT NULL DEFAULT 0.00,
    total_price           DECIMAL(10, 2) NOT NULL,
    discount_code         VARCHAR(16)    NOT NULL,
    used_discount_code    VARCHAR(16)    NULL,
    created_at            TIMESTAMP      NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at            TIMESTAMP      NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    PRIMARY KEY (id),
    UNIQUE KEY uk_orders_discount_code (discount_code),
    UNIQUE KEY uk_orders_used_discount_code (used_discount_code),
    KEY idx_orders_status (status),
    CONSTRAINT fk_orders_customer FOREIGN KEY (customer_id) REFERENCES `user` (id),
    CONSTRAINT fk_orders_cook FOREIGN KEY (cook_id) REFERENCES `user` (id),
    CONSTRAINT fk_orders_courier FOREIGN KEY (courier_id) REFERENCES `user` (id),
    CONSTRAINT chk_orders_subtotal CHECK (subtotal >= 0),
    CONSTRAINT chk_orders_discount CHECK (discount_amount >= 0 AND discount_amount <= subtotal),
    CONSTRAINT chk_orders_total CHECK (total_price = subtotal - discount_amount)
) ENGINE = InnoDB;

CREATE TABLE order_item (
    id             BIGINT                            NOT NULL AUTO_INCREMENT,
    order_id       BIGINT                            NOT NULL,
    pizza_size_id  BIGINT                            NULL,
    pizza_name     VARCHAR(128)                      NOT NULL,
    size           ENUM ('SMALL', 'MEDIUM', 'LARGE') NOT NULL,
    diameter_cm    SMALLINT                          NOT NULL,
    unit_price     DECIMAL(10, 2)                    NOT NULL,
    quantity       INT                               NOT NULL,
    created_at     TIMESTAMP                         NOT NULL DEFAULT CURRENT_TIMESTAMP,
    PRIMARY KEY (id),
    CONSTRAINT fk_order_item_order FOREIGN KEY (order_id) REFERENCES orders (id) ON DELETE CASCADE,
    CONSTRAINT fk_order_item_pizza_size FOREIGN KEY (pizza_size_id) REFERENCES pizza_size (id) ON DELETE SET NULL,
    CONSTRAINT chk_order_item_unit_price CHECK (unit_price > 0),
    CONSTRAINT chk_order_item_quantity CHECK (quantity BETWEEN 1 AND 20)
) ENGINE = InnoDB;

CREATE TABLE order_status_history (
    id             BIGINT    NOT NULL AUTO_INCREMENT,
    order_id       BIGINT    NOT NULL,
    changed_by_id  BIGINT    NULL,
    old_status     ENUM ('NEW', 'IN_PREPARATION', 'READY', 'DELIVERING', 'DELIVERED', 'CANCELLED') NULL,
    new_status     ENUM ('NEW', 'IN_PREPARATION', 'READY', 'DELIVERING', 'DELIVERED', 'CANCELLED') NOT NULL,
    created_at     TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    PRIMARY KEY (id),
    KEY idx_order_status_history_order_created (order_id, created_at),
    CONSTRAINT fk_order_status_history_order FOREIGN KEY (order_id) REFERENCES orders (id) ON DELETE CASCADE,
    CONSTRAINT fk_order_status_history_user FOREIGN KEY (changed_by_id) REFERENCES `user` (id) ON DELETE SET NULL
) ENGINE = InnoDB;

USE pizzeria;
SET NAMES utf8mb4;
SET @import_time = NOW();

INSERT INTO role (id, name) VALUES
    (1, 'CUSTOMER'),
    (2, 'COOK'),
    (3, 'COURIER');

INSERT INTO `user` (id, first_name, last_name, email, password) VALUES
    (1, 'Ján', 'Novák', 'zakaznik1@pizzeria.sk', '$2a$10$EcRgZrQt1O33zCTvrSQFSuHqc0jvhhPKvOtCUN/oQfUXivLi/zP06'),
    (2, 'Mária', 'Kováčová', 'zakaznik2@pizzeria.sk', '$2a$10$95x8sDIXWdOUv/ZwI5/UWeh1yUaqu0XD0l2Lf8D.k5F0U0jLtf8fa'),
    (3, 'Peter', 'Varga', 'kuchar1@pizzeria.sk', '$2a$10$RHHnhxEfxX0thny7wWVLYOR.IWFRajF9neGAQLv6dgGVvvDjLOwQm'),
    (4, 'Eva', 'Horváthová', 'kuchar2@pizzeria.sk', '$2a$10$NQZ0N4FwHZf61Fr6N6gwLeEUbp.X3QF90n5sbm.8Aro9KnkAvMjiW'),
    (5, 'Tomáš', 'Baláž', 'kurier1@pizzeria.sk', '$2a$10$9FsDLLjZxqwoufF7lI.pyulDqh2EEIp7t.EOyvAoC00qg7oy/qAAS'),
    (6, 'Lucia', 'Molnárová', 'kurier2@pizzeria.sk', '$2a$10$lqaC8GMptFPL2QAijUztWOLpv.2TtUgQDeI0lWx6YHsyheo77IB3O');

INSERT INTO user_role (user_id, role_id) VALUES
    (1, 1),
    (2, 1),
    (3, 2),
    (4, 2),
    (5, 3),
    (6, 3);

INSERT INTO user_profile (user_id, phone, street, city, postal_code) VALUES
    (1, '+421 900 111 001', 'Štúrova 12', 'Nitra', '949 01'),
    (2, '+421 900 111 002', 'Mostná 5', 'Nitra', '949 01'),
    (3, '+421 900 222 001', NULL, NULL, NULL),
    (4, '+421 900 222 002', NULL, NULL, NULL),
    (5, '+421 900 333 001', NULL, NULL, NULL),
    (6, '+421 900 333 002', NULL, NULL, NULL);

INSERT INTO ingredient (id, name, vegetarian, vegan, pizza_base) VALUES
    (1, 'Paradajkový základ', 1, 1, 1),
    (2, 'Smotanový základ', 1, 0, 1),
    (3, 'Syr', 1, 0, 0),
    (4, 'Mozzarella', 1, 0, 0),
    (5, 'Niva', 1, 0, 0),
    (6, 'Ementál', 1, 0, 0),
    (7, 'Oregano', 1, 1, 0),
    (8, 'Prosciutto', 0, 0, 0),
    (9, 'Šunka', 0, 0, 0),
    (10, 'Saláma', 0, 0, 0),
    (11, 'Slanina', 0, 0, 0),
    (12, 'Klobása', 0, 0, 0),
    (13, 'Šampiňóny', 1, 1, 0),
    (14, 'Kukurica', 1, 1, 0),
    (15, 'Čierne olivy', 1, 1, 0),
    (16, 'Čerstvá paradajka', 1, 1, 0),
    (17, 'Brokolica', 1, 1, 0),
    (18, 'Chilli papričky', 1, 1, 0),
    (19, 'Červená fazuľa', 1, 1, 0),
    (20, 'Zmes morských plodov', 0, 0, 0),
    (21, 'Vajce', 1, 0, 0),
    (22, 'Rukola', 1, 1, 0),
    (23, 'Ananás', 1, 1, 0),
    (24, 'Cibuľa', 1, 1, 0),
    (25, 'Bryndza', 1, 0, 0),
    (26, 'Cesnak', 1, 1, 0);

INSERT INTO tag (id, name, slug) VALUES
    (1, 'Vegetariánska', 'vegetarianska'),
    (2, 'Pikantná', 'pikantna'),
    (3, 'Mäsová', 'masova'),
    (4, 'Morské plody', 'morske-plody'),
    (5, 'Odporúčame', 'odporucame');

INSERT INTO pizza (id, name, slug, description, image_url) VALUES
    (1, 'Margherita', 'margherita', 'Klasika z Talianska: sladkastá paradajková omáčka, roztopený syr a štipka sušeného oregana.', '/images/pizzas/margherita.webp'),
    (2, 'Bianco', 'bianco', 'Biela pizza bez paradajok. Na smotanovom základe sa topí mozzarella, k nej pribudli jemné plátky prosciutta a výrazná niva.', '/images/pizzas/bianco.webp'),
    (3, 'Vegetariana', 'vegetariana', 'Záhradná pizza plná zeleniny: šampiňóny, kukurica, čierne olivy, čerstvá paradajka a brokolica.', '/images/pizzas/vegetariana.webp'),
    (4, 'Mexicana', 'mexicana', 'Pálivá pizza so slaninou, klobásou a chilli papričkami, doplnená kukuricou, olivami a červenou fazuľou.', '/images/pizzas/mexicana.webp'),
    (5, 'Di Mare', 'di-mare', 'Pizza z morskej ponuky: zmes morských plodov a čierne olivy na paradajkovom základe.', '/images/pizzas/di-mare.webp'),
    (6, 'Quattro Formaggi', 'quattro-formaggi', 'Pre milovníkov syra: syr, mozzarella, niva a ementál dohromady dávajú krémovú a sýtu chuť.', '/images/pizzas/quattro-formaggi.webp'),
    (7, 'O Sole Mio', 'o-sole-mio', 'Sýta pizza so šunkou, salámou a slaninou, ktorú dopĺňa vajíčko uprostred.', '/images/pizzas/o-sole-mio.webp'),
    (8, 'Di Parma', 'di-parma', 'Elegantná pizza s prosciuttom, čerstvou paradajkou, mozzarellou a rukolou.', '/images/pizzas/di-parma.webp'),
    (9, 'Hawai', 'hawai', 'Sladko-slaná kombinácia šunky a šťavnatých kúskov ananásu.', '/images/pizzas/hawai.webp'),
    (10, 'Gazdovská', 'gazdovska', 'Slovenská pizza plná chutí: šunka, slanina, šampiňóny, cibuľa, bryndza a cesnak.', '/images/pizzas/gazdovska.webp');

INSERT INTO pizza_size (id, pizza_id, size, diameter_cm, price) VALUES
    (1, 1, 'SMALL', 25, 5.90),
    (2, 1, 'MEDIUM', 32, 7.90),
    (3, 1, 'LARGE', 40, 9.90),
    (4, 2, 'SMALL', 25, 7.20),
    (5, 2, 'MEDIUM', 32, 9.40),
    (6, 2, 'LARGE', 40, 11.90),
    (7, 3, 'SMALL', 25, 6.90),
    (8, 3, 'MEDIUM', 32, 8.90),
    (9, 3, 'LARGE', 40, 11.20),
    (10, 4, 'SMALL', 25, 7.40),
    (11, 4, 'MEDIUM', 32, 9.60),
    (12, 4, 'LARGE', 40, 12.10),
    (13, 5, 'SMALL', 25, 8.20),
    (14, 5, 'MEDIUM', 32, 10.60),
    (15, 5, 'LARGE', 40, 13.40),
    (16, 6, 'SMALL', 25, 7.60),
    (17, 6, 'MEDIUM', 32, 9.90),
    (18, 6, 'LARGE', 40, 12.50),
    (19, 7, 'SMALL', 25, 7.30),
    (20, 7, 'MEDIUM', 32, 9.50),
    (21, 7, 'LARGE', 40, 12.00),
    (22, 8, 'SMALL', 25, 8.40),
    (23, 8, 'MEDIUM', 32, 10.80),
    (24, 8, 'LARGE', 40, 13.60),
    (25, 9, 'SMALL', 25, 6.90),
    (26, 9, 'MEDIUM', 32, 8.90),
    (27, 9, 'LARGE', 40, 11.40),
    (28, 10, 'SMALL', 25, 7.50),
    (29, 10, 'MEDIUM', 32, 9.70),
    (30, 10, 'LARGE', 40, 12.30);

INSERT INTO pizza_ingredient (pizza_id, ingredient_id) VALUES
    (1, 1),
    (1, 3),
    (1, 7),
    (2, 2),
    (2, 4),
    (2, 8),
    (2, 5),
    (2, 7),
    (3, 1),
    (3, 3),
    (3, 13),
    (3, 14),
    (3, 15),
    (3, 16),
    (3, 17),
    (3, 7),
    (4, 1),
    (4, 3),
    (4, 11),
    (4, 12),
    (4, 18),
    (4, 14),
    (4, 15),
    (4, 19),
    (4, 7),
    (5, 1),
    (5, 3),
    (5, 20),
    (5, 15),
    (5, 7),
    (6, 1),
    (6, 3),
    (6, 4),
    (6, 5),
    (6, 6),
    (6, 7),
    (7, 1),
    (7, 3),
    (7, 9),
    (7, 10),
    (7, 11),
    (7, 21),
    (7, 7),
    (8, 1),
    (8, 3),
    (8, 8),
    (8, 16),
    (8, 4),
    (8, 22),
    (8, 7),
    (9, 1),
    (9, 3),
    (9, 9),
    (9, 23),
    (9, 7),
    (10, 1),
    (10, 3),
    (10, 9),
    (10, 11),
    (10, 13),
    (10, 24),
    (10, 25),
    (10, 26),
    (10, 7);

INSERT INTO pizza_tag (pizza_id, tag_id) VALUES
    (1, 1),
    (1, 5),
    (2, 3),
    (3, 1),
    (4, 2),
    (4, 3),
    (5, 4),
    (5, 5),
    (6, 1),
    (7, 3),
    (8, 3),
    (8, 5),
    (9, 3),
    (10, 3),
    (10, 2);

INSERT INTO cart (id, user_id) VALUES
    (1, 1),
    (2, 2);

INSERT INTO cart_item (cart_id, pizza_size_id, quantity) VALUES
    (1, 2, 2),
    (1, 10, 1),
    (1, 24, 1);

INSERT INTO orders (id, customer_id, cook_id, courier_id, status, customer_first_name, customer_last_name, customer_email, customer_phone, delivery_street, delivery_city, delivery_postal_code, payment_method, note, subtotal, discount_amount, total_price, discount_code, used_discount_code, created_at, updated_at) VALUES
    (1, 1, 3, 5, 'DELIVERED', 'Ján', 'Novák', 'zakaznik1@pizzeria.sk', '+421 900 111 001', 'Štúrova 12', 'Nitra', '949 01', 'CASH', NULL, 27.20, 0.00, 27.20, 'ZLAVA-J7K2M9', NULL, '2026-11-20 12:10:00', '2026-11-20 13:15:00'),
    (2, 2, 4, 6, 'DELIVERED', 'Mária', 'Kováčová', 'zakaznik2@pizzeria.sk', '+421 900 111 002', 'Mostná 5', 'Nitra', '949 01', 'CARD', 'Zvonček nefunguje, prosím zavolajte.', 29.20, 0.00, 29.20, 'ZLAVA-Q4W8R1', NULL, '2026-11-22 18:30:00', '2026-11-22 19:35:00'),
    (3, 1, 3, 6, 'DELIVERED', 'Ján', 'Novák', 'zakaznik1@pizzeria.sk', '+421 900 111 001', 'Štúrova 12', 'Nitra', '949 01', 'CARD', NULL, 21.00, 2.10, 18.90, 'ZLAVA-B5N3T6', 'ZLAVA-J7K2M9', '2026-12-01 19:05:00', '2026-12-01 20:10:00'),
    (4, 2, NULL, NULL, 'CANCELLED', 'Mária', 'Kováčová', 'zakaznik2@pizzeria.sk', '+421 900 111 002', 'Mostná 5', 'Nitra', '949 01', 'CASH', NULL, 10.60, 0.00, 10.60, 'ZLAVA-C2D9X7', NULL, '2026-12-03 13:15:00', '2026-12-03 13:27:00'),
    (5, 2, 4, 5, 'DELIVERING', 'Mária', 'Kováčová', 'zakaznik2@pizzeria.sk', '+421 900 111 002', 'Mostná 5', 'Nitra', '949 01', 'CASH', NULL, 19.20, 0.00, 19.20, 'ZLAVA-F8H1L4', NULL, @import_time - INTERVAL 55 MINUTE, @import_time - INTERVAL 18 MINUTE),
    (6, 1, 3, NULL, 'READY', 'Ján', 'Novák', 'zakaznik1@pizzeria.sk', '+421 900 111 001', 'Štúrova 12', 'Nitra', '949 01', 'CARD', NULL, 19.00, 0.00, 19.00, 'ZLAVA-G3P7S2', NULL, @import_time - INTERVAL 34 MINUTE, @import_time - INTERVAL 6 MINUTE),
    (7, 2, 4, NULL, 'IN_PREPARATION', 'Mária', 'Kováčová', 'zakaznik2@pizzeria.sk', '+421 900 111 002', 'Mostná 5', 'Nitra', '949 01', 'CASH', NULL, 19.30, 0.00, 19.30, 'ZLAVA-K6V2Y9', NULL, @import_time - INTERVAL 17 MINUTE, @import_time - INTERVAL 11 MINUTE),
    (8, 1, NULL, NULL, 'NEW', 'Ján', 'Novák', 'zakaznik1@pizzeria.sk', '+421 900 111 001', 'Štúrova 12', 'Nitra', '949 01', 'CASH', 'Bez cibule, prosím.', 20.30, 0.00, 20.30, 'ZLAVA-M1Z5A8', NULL, @import_time - INTERVAL 4 MINUTE, @import_time - INTERVAL 4 MINUTE);

INSERT INTO order_item (order_id, pizza_size_id, pizza_name, size, diameter_cm, unit_price, quantity, created_at) VALUES
    (1, 2, 'Margherita', 'MEDIUM', 32, 7.90, 2, '2026-11-20 12:10:00'),
    (1, 27, 'Hawai', 'LARGE', 40, 11.40, 1, '2026-11-20 12:10:00'),
    (2, 18, 'Quattro Formaggi', 'LARGE', 40, 12.50, 1, '2026-11-22 18:30:00'),
    (2, 23, 'Di Parma', 'MEDIUM', 32, 10.80, 1, '2026-11-22 18:30:00'),
    (2, 1, 'Margherita', 'SMALL', 25, 5.90, 1, '2026-11-22 18:30:00'),
    (3, 12, 'Mexicana', 'LARGE', 40, 12.10, 1, '2026-12-01 19:05:00'),
    (3, 8, 'Vegetariana', 'MEDIUM', 32, 8.90, 1, '2026-12-01 19:05:00'),
    (4, 14, 'Di Mare', 'MEDIUM', 32, 10.60, 1, '2026-12-03 13:15:00'),
    (5, 30, 'Gazdovská', 'LARGE', 40, 12.30, 1, @import_time - INTERVAL 55 MINUTE),
    (5, 25, 'Hawai', 'SMALL', 25, 6.90, 1, @import_time - INTERVAL 55 MINUTE),
    (6, 20, 'O Sole Mio', 'MEDIUM', 32, 9.50, 2, @import_time - INTERVAL 34 MINUTE),
    (7, 5, 'Bianco', 'MEDIUM', 32, 9.40, 1, @import_time - INTERVAL 17 MINUTE),
    (7, 3, 'Margherita', 'LARGE', 40, 9.90, 1, @import_time - INTERVAL 17 MINUTE),
    (8, 7, 'Vegetariana', 'SMALL', 25, 6.90, 1, @import_time - INTERVAL 4 MINUTE),
    (8, 15, 'Di Mare', 'LARGE', 40, 13.40, 1, @import_time - INTERVAL 4 MINUTE);

INSERT INTO order_status_history (order_id, changed_by_id, old_status, new_status, created_at) VALUES
    (1, 1, NULL, 'NEW', '2026-11-20 12:10:00'),
    (1, 3, 'NEW', 'IN_PREPARATION', '2026-11-20 12:15:00'),
    (1, 3, 'IN_PREPARATION', 'READY', '2026-11-20 12:35:00'),
    (1, 5, 'READY', 'DELIVERING', '2026-11-20 12:45:00'),
    (1, 5, 'DELIVERING', 'DELIVERED', '2026-11-20 13:15:00'),
    (2, 2, NULL, 'NEW', '2026-11-22 18:30:00'),
    (2, 4, 'NEW', 'IN_PREPARATION', '2026-11-22 18:35:00'),
    (2, 4, 'IN_PREPARATION', 'READY', '2026-11-22 18:55:00'),
    (2, 6, 'READY', 'DELIVERING', '2026-11-22 19:05:00'),
    (2, 6, 'DELIVERING', 'DELIVERED', '2026-11-22 19:35:00'),
    (3, 1, NULL, 'NEW', '2026-12-01 19:05:00'),
    (3, 3, 'NEW', 'IN_PREPARATION', '2026-12-01 19:10:00'),
    (3, 3, 'IN_PREPARATION', 'READY', '2026-12-01 19:30:00'),
    (3, 6, 'READY', 'DELIVERING', '2026-12-01 19:40:00'),
    (3, 6, 'DELIVERING', 'DELIVERED', '2026-12-01 20:10:00'),
    (4, 2, NULL, 'NEW', '2026-12-03 13:15:00'),
    (4, 2, 'NEW', 'CANCELLED', '2026-12-03 13:27:00'),
    (5, 2, NULL, 'NEW', @import_time - INTERVAL 55 MINUTE),
    (5, 4, 'NEW', 'IN_PREPARATION', @import_time - INTERVAL 50 MINUTE),
    (5, 4, 'IN_PREPARATION', 'READY', @import_time - INTERVAL 30 MINUTE),
    (5, 5, 'READY', 'DELIVERING', @import_time - INTERVAL 18 MINUTE),
    (6, 1, NULL, 'NEW', @import_time - INTERVAL 34 MINUTE),
    (6, 3, 'NEW', 'IN_PREPARATION', @import_time - INTERVAL 29 MINUTE),
    (6, 3, 'IN_PREPARATION', 'READY', @import_time - INTERVAL 6 MINUTE),
    (7, 2, NULL, 'NEW', @import_time - INTERVAL 17 MINUTE),
    (7, 4, 'NEW', 'IN_PREPARATION', @import_time - INTERVAL 11 MINUTE),
    (8, 1, NULL, 'NEW', @import_time - INTERVAL 4 MINUTE);
