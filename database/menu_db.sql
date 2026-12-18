-- ============================================================
-- CSDL cho Menu Service (MySQL): tao moi menu_db + bang + du lieu mau
-- Cach dung: MySQL Workbench -> File > Open SQL Script -> chon file nay
--            -> bam bieu tuong tia set (Execute) de chay TOAN BO file.
-- File tu xoa menu_db cu (neu co) roi tao lai, nen co the chay lai nhieu lan.
-- Sau khi import, chay menu-service binh thuong (ddl-auto=update se
-- giu nguyen cac bang nay).
-- ============================================================
SET NAMES utf8mb4;
SET FOREIGN_KEY_CHECKS = 0;

DROP DATABASE IF EXISTS menu_db;
CREATE DATABASE menu_db CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
USE menu_db;

CREATE TABLE categories (
  id          BIGINT       NOT NULL AUTO_INCREMENT,
  name        VARCHAR(100) NOT NULL,
  description VARCHAR(255) NULL,
  PRIMARY KEY (id),
  UNIQUE KEY uk_categories_name (name)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

CREATE TABLE menu_items (
  id          BIGINT        NOT NULL AUTO_INCREMENT,
  name        VARCHAR(150)  NOT NULL,
  description VARCHAR(500)  NULL,
  price       DECIMAL(10,2) NOT NULL,
  image_url   VARCHAR(500)  NULL,
  available   BIT(1)        NOT NULL,
  category_id BIGINT        NOT NULL,
  PRIMARY KEY (id),
  CONSTRAINT fk_menu_items_category FOREIGN KEY (category_id) REFERENCES categories (id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

CREATE TABLE menu_item_sizes (
  id            BIGINT        NOT NULL AUTO_INCREMENT,
  menu_item_id  BIGINT        NOT NULL,
  size_name     VARCHAR(20)   NOT NULL,
  extra_price   DECIMAL(10,2) NOT NULL,
  PRIMARY KEY (id),
  UNIQUE KEY uk_menu_item_size (menu_item_id, size_name),
  CONSTRAINT fk_sizes_menu_item FOREIGN KEY (menu_item_id) REFERENCES menu_items (id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

CREATE TABLE menu_item_images (
  id            BIGINT       NOT NULL AUTO_INCREMENT,
  menu_item_id  BIGINT       NOT NULL,
  image_url     VARCHAR(500) NOT NULL,
  is_primary    BIT(1)       NOT NULL,
  PRIMARY KEY (id),
  CONSTRAINT fk_images_menu_item FOREIGN KEY (menu_item_id) REFERENCES menu_items (id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

CREATE TABLE toppings (
  id        BIGINT        NOT NULL AUTO_INCREMENT,
  name      VARCHAR(100)  NOT NULL,
  price     DECIMAL(10,2) NOT NULL,
  available BIT(1)        NOT NULL,
  PRIMARY KEY (id),
  UNIQUE KEY uk_toppings_name (name)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

SET FOREIGN_KEY_CHECKS = 1;

-- 1. categories (6 bản ghi)
INSERT INTO categories (id, name, description) VALUES
  (1, 'Trà sữa', 'Trà sữa các loại, thơm béo'),
  (2, 'Trà trái cây', 'Trà kết hợp trái cây tươi, thanh mát'),
  (3, 'Cà phê', 'Cà phê pha phin truyền thống'),
  (4, 'Đá xay', 'Đồ uống xay lạnh'),
  (5, 'Sinh tố', 'Sinh tố trái cây tươi'),
  (6, 'Trà nguyên chất', 'Trà thuần vị, ít ngọt');

-- 2. menu_items (12 bản ghi)
INSERT INTO menu_items (id, name, description, price, image_url, available, category_id) VALUES
  (1, 'Trà sữa trân châu đường đen', 'Trà sữa béo thơm, trân châu đường đen nấu mỗi ngày', 35000, 'https://placehold.co/600x600/F1DEC4/6B3F1D?text=Tra+Sua+Tran+Chau+Duong+Den', 1, 1),
  (2, 'Trà sữa truyền thống', 'Hồng trà đậm vị hòa cùng sữa tươi', 30000, 'https://placehold.co/600x600/F1DEC4/6B3F1D?text=Tra+Sua+Truyen+Thong', 1, 1),
  (3, 'Trà sữa matcha', 'Matcha Nhật Bản xanh mịn, béo nhẹ', 40000, 'https://placehold.co/600x600/F1DEC4/6B3F1D?text=Tra+Sua+Matcha', 1, 1),
  (4, 'Trà sữa khoai môn', 'Khoai môn tím thơm bùi, vị ngọt dịu', 38000, 'https://placehold.co/600x600/F1DEC4/6B3F1D?text=Tra+Sua+Khoai+Mon', 1, 1),
  (5, 'Trà đào cam sả', 'Trà đen, đào miếng, cam tươi và sả thơm', 42000, 'https://placehold.co/600x600/F1DEC4/6B3F1D?text=Tra+Dao+Cam+Sa', 1, 2),
  (6, 'Trà vải hoa hồng', 'Trà hoa hồng thơm nhẹ cùng vải thiều', 40000, 'https://placehold.co/600x600/F1DEC4/6B3F1D?text=Tra+Vai+Hoa+Hong', 1, 2),
  (7, 'Trà ô long nhài', 'Ô long hương nhài thanh, hậu vị ngọt', 25000, 'https://placehold.co/600x600/F1DEC4/6B3F1D?text=Tra+O+Long+Nhai', 1, 6),
  (8, 'Cà phê sữa đá', 'Cà phê phin đậm đà, sữa đặc', 25000, 'https://placehold.co/600x600/F1DEC4/6B3F1D?text=Ca+Phe+Sua+Da', 1, 3),
  (9, 'Bạc xỉu', 'Nhiều sữa, ít cà phê, ngọt béo dễ uống', 28000, 'https://placehold.co/600x600/F1DEC4/6B3F1D?text=Bac+Xiu', 1, 3),
  (10, 'Matcha đá xay', 'Matcha xay lạnh phủ kem tươi', 45000, 'https://placehold.co/600x600/F1DEC4/6B3F1D?text=Matcha+Da+Xay', 1, 4),
  (11, 'Chocolate đá xay', 'Chocolate đậm vị xay cùng đá, phủ kem', 45000, 'https://placehold.co/600x600/F1DEC4/6B3F1D?text=Chocolate+Da+Xay', 1, 4),
  (12, 'Sinh tố bơ', 'Bơ sáp xay mịn cùng sữa đặc', 48000, 'https://placehold.co/600x600/F1DEC4/6B3F1D?text=Sinh+To+Bo', 1, 5);

-- 3. menu_item_sizes (size M giá gốc, size L cộng thêm)
INSERT INTO menu_item_sizes (id, menu_item_id, size_name, extra_price) VALUES
  (1, 1, 'M', 0),
  (2, 1, 'L', 7000),
  (3, 2, 'M', 0),
  (4, 2, 'L', 7000),
  (5, 3, 'M', 0),
  (6, 3, 'L', 7000),
  (7, 4, 'M', 0),
  (8, 4, 'L', 7000),
  (9, 5, 'M', 0),
  (10, 5, 'L', 7000),
  (11, 6, 'M', 0),
  (12, 6, 'L', 7000),
  (13, 7, 'M', 0),
  (14, 7, 'L', 7000),
  (15, 8, 'M', 0),
  (16, 8, 'L', 7000),
  (17, 9, 'M', 0),
  (18, 9, 'L', 7000),
  (19, 10, 'M', 0),
  (20, 10, 'L', 10000),
  (21, 11, 'M', 0),
  (22, 11, 'L', 10000),
  (23, 12, 'M', 0),
  (24, 12, 'L', 10000);

-- 4. menu_item_images (ảnh đại diện của từng đồ uống)
INSERT INTO menu_item_images (id, menu_item_id, image_url, is_primary) VALUES
  (1, 1, 'https://placehold.co/600x600/F1DEC4/6B3F1D?text=Tra+Sua+Tran+Chau+Duong+Den', 1),
  (2, 2, 'https://placehold.co/600x600/F1DEC4/6B3F1D?text=Tra+Sua+Truyen+Thong', 1),
  (3, 3, 'https://placehold.co/600x600/F1DEC4/6B3F1D?text=Tra+Sua+Matcha', 1),
  (4, 4, 'https://placehold.co/600x600/F1DEC4/6B3F1D?text=Tra+Sua+Khoai+Mon', 1),
  (5, 5, 'https://placehold.co/600x600/F1DEC4/6B3F1D?text=Tra+Dao+Cam+Sa', 1),
  (6, 6, 'https://placehold.co/600x600/F1DEC4/6B3F1D?text=Tra+Vai+Hoa+Hong', 1),
  (7, 7, 'https://placehold.co/600x600/F1DEC4/6B3F1D?text=Tra+O+Long+Nhai', 1),
  (8, 8, 'https://placehold.co/600x600/F1DEC4/6B3F1D?text=Ca+Phe+Sua+Da', 1),
  (9, 9, 'https://placehold.co/600x600/F1DEC4/6B3F1D?text=Bac+Xiu', 1),
  (10, 10, 'https://placehold.co/600x600/F1DEC4/6B3F1D?text=Matcha+Da+Xay', 1),
  (11, 11, 'https://placehold.co/600x600/F1DEC4/6B3F1D?text=Chocolate+Da+Xay', 1),
  (12, 12, 'https://placehold.co/600x600/F1DEC4/6B3F1D?text=Sinh+To+Bo', 1);

-- 5. toppings (8 bản ghi)
INSERT INTO toppings (id, name, price, available) VALUES
  (1, 'Trân châu đen', 8000, 1),
  (2, 'Trân châu trắng', 8000, 1),
  (3, 'Pudding trứng', 10000, 1),
  (4, 'Thạch dừa', 7000, 1),
  (5, 'Thạch trái cây', 7000, 1),
  (6, 'Kem cheese', 12000, 1),
  (7, 'Sương sáo', 7000, 1),
  (8, 'Khoai môn dẻo', 9000, 1);

-- Kiem tra nhanh
SELECT 'categories' AS bang, COUNT(*) AS so_dong FROM categories
UNION ALL SELECT 'menu_items', COUNT(*) FROM menu_items
UNION ALL SELECT 'menu_item_sizes', COUNT(*) FROM menu_item_sizes
UNION ALL SELECT 'menu_item_images', COUNT(*) FROM menu_item_images
UNION ALL SELECT 'toppings', COUNT(*) FROM toppings;
