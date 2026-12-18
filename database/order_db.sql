-- ============================================================
-- CSDL cho Order Service (SQL Server): tao moi order_db + 4 bang
-- Cach dung: VS Code (extension SQL Server) hoac SSMS
--   -> ket noi bang user sa -> mo file nay -> chay TOAN BO file.
-- File tu xoa order_db cu (neu co) roi tao lai, nen chay lai nhieu lan duoc.
-- Don hang / gio hang se phat sinh khi dat hang tren giao dien Client,
-- nen khong co du lieu mau.
-- ============================================================
USE master;
GO

IF DB_ID('order_db') IS NOT NULL
BEGIN
    ALTER DATABASE order_db SET SINGLE_USER WITH ROLLBACK IMMEDIATE;
    DROP DATABASE order_db;
END
GO

CREATE DATABASE order_db;
GO

USE order_db;
GO

CREATE TABLE carts (
    id              BIGINT IDENTITY(1,1) NOT NULL PRIMARY KEY,
    customer_name   NVARCHAR(100) NOT NULL,
    customer_phone  NVARCHAR(15)  NULL,
    created_at      DATETIME2(6)  NOT NULL
);
GO

CREATE TABLE cart_items (
    id            BIGINT IDENTITY(1,1) NOT NULL PRIMARY KEY,
    cart_id       BIGINT         NOT NULL,
    menu_item_id  BIGINT         NOT NULL,
    item_name     NVARCHAR(150)  NOT NULL,
    unit_price    DECIMAL(10,2)  NOT NULL,
    quantity      INT            NOT NULL,
    size_name     NVARCHAR(20)   NULL,
    toppings      NVARCHAR(255)  NULL,
    note          NVARCHAR(255)  NULL,
    CONSTRAINT fk_cart_items_cart FOREIGN KEY (cart_id) REFERENCES carts (id)
);
GO

CREATE TABLE orders (
    id                BIGINT IDENTITY(1,1) NOT NULL PRIMARY KEY,
    customer_name     NVARCHAR(100)  NOT NULL,
    customer_phone    NVARCHAR(15)   NULL,
    order_type        VARCHAR(20)    NOT NULL
        CHECK (order_type IN ('DINE_IN','TAKE_AWAY','DELIVERY')),
    delivery_address  NVARCHAR(255)  NULL,
    note              NVARCHAR(255)  NULL,
    status            VARCHAR(20)    NOT NULL
        CHECK (status IN ('PENDING','CONFIRMED','PREPARING','READY','COMPLETED','CANCELLED')),
    total_amount      DECIMAL(12,2)  NOT NULL,
    created_at        DATETIME2(6)   NOT NULL
);
GO

CREATE TABLE order_items (
    id            BIGINT IDENTITY(1,1) NOT NULL PRIMARY KEY,
    order_id      BIGINT         NOT NULL,
    menu_item_id  BIGINT         NOT NULL,
    item_name     NVARCHAR(150)  NOT NULL,
    unit_price    DECIMAL(10,2)  NOT NULL,
    quantity      INT            NOT NULL,
    size_name     NVARCHAR(20)   NULL,
    toppings      NVARCHAR(255)  NULL,
    note          NVARCHAR(255)  NULL,
    CONSTRAINT fk_order_items_order FOREIGN KEY (order_id) REFERENCES orders (id)
);
GO

-- Kiem tra: phai thay 4 bang
SELECT name AS ten_bang FROM sys.tables ORDER BY name;
GO
