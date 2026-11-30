--liquibase formatted sql

--changeset collins:rename-table-medicine-to-product
ALTER TABLE medicine RENAME TO product;


--changeset collins:update-fks-medicine-to-product

-- cart_product → product
ALTER TABLE cart_product
DROP CONSTRAINT IF EXISTS FK_CARTPRODUCT_ON_PRODUCT;

ALTER TABLE cart_product
    ADD CONSTRAINT FK_CARTPRODUCT_ON_PRODUCT
        FOREIGN KEY (product_id) REFERENCES product (id);


-- prescription-item → product
ALTER TABLE "prescription-item"
DROP CONSTRAINT IF EXISTS "FK_PRESCRIPTION-ITEM_ON_PRODUCT";

ALTER TABLE "prescription-item"
    ADD CONSTRAINT "FK_PRESCRIPTION-ITEM_ON_PRODUCT"
        FOREIGN KEY (product_id) REFERENCES product (id);


-- orders_products → product
ALTER TABLE orders_products
DROP CONSTRAINT IF EXISTS fk_ordpro_on_product;

ALTER TABLE orders_products
    ADD CONSTRAINT fk_ordpro_on_product
        FOREIGN KEY (products_id) REFERENCES product (id);


-- special_offers → product
ALTER TABLE special_offers
DROP CONSTRAINT IF EXISTS FK_SPECIALOFFERS_ON_PRODUCT;

ALTER TABLE special_offers
    ADD CONSTRAINT FK_SPECIALOFFERS_ON_PRODUCT
        FOREIGN KEY (product_id) REFERENCES product (id);


-- product_condition → product
ALTER TABLE product_condition
DROP CONSTRAINT IF EXISTS fk_procon_on_product;

ALTER TABLE product_condition
    ADD CONSTRAINT fk_procon_on_product
        FOREIGN KEY (product_id) REFERENCES product (id);