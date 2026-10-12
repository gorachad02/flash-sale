CREATE TABLE flash_sale_products (
    id BIGINT NOT NULL PRIMARY KEY,
    product_sku BIGINT NOT NULL UNIQUE,
    sale_date DATE NOT NULL,
    start_time TIME NOT NULL,
    end_time TIME NOT NULL,
    status TEXT NOT NULL,
    published BOOLEAN NOT NULL DEFAULT FALSE,
    total_quantity INT NOT NULL,
    order_limit INT NOT NULL,
    sale_price_per_unit DECIMAL NOT NULL,
    created_at TIMESTAMP DEFAULT NOW(),
    updated_at TIMESTAMP,
    version BIGINT NOT NULL DEFAULT 0
);

CREATE INDEX idx_flash_sale_products_sale_date ON flash_sale_products(sale_date);
CREATE INDEX idx_flash_sale_products_start_time ON flash_sale_products(start_time);
CREATE INDEX idx_flash_sale_products_status on flash_sale_products(status);

CREATE TABLE flash_sale_inventory (
    id BIGINT NOT NULL PRIMARY KEY,
    flash_sale_id BIGINT NOT NULL UNIQUE REFERENCES flash_Sale_products(id),
    product_sku BIGINT NOT NULL UNIQUE,
    status TEXT NOT NULL,
    total INT NOT NULL,
    sold INT NOT NULL,
    created_at TIMESTAMP DEFAULT NOW(),
    updated_at TIMESTAMP,
    version BIGINT NOT NULL DEFAULT 0
);

CREATE INDEX idx_flash_sale_inventory_status ON flash_sale_inventory (status);

CREATE TABLE flash_sale_orders (
    id BIGINT NOT NULL PRIMARY KEY,
    flash_sale_id BIGINT NOT NULL REFERENCES flash_sale_products(id),
    user_id UUID NOT NULL UNIQUE,
    quantity INT NOT NULL,
    final_price DECIMAL NOT NULL,
    status TEXT NOT NULL ,
    created_at TIMESTAMP DEFAULT NOW(),
    version BIGINT NOT NULL DEFAULT 0
);

CREATE INDEX idx_flash_sale_orders_status ON flash_sale_orders (status);