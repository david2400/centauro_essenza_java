-- =============================================================================
-- Vendedores de prueba para la tienda (base storeweb de draco). SOLO DESARROLLO.
--
-- Crea 2 vendedores externos aprobados y les publica ofertas sobre SKUs que ya existen en el catálogo, para ver con
-- datos reales: /vendedor/{id}, "Vendido por" y las opciones de compra en la ficha, y el filtro por vendedor.
-- No toca productos, marcas ni SKUs existentes: solo agrega filas en mp_sellers y mp_offers.
--
-- Uso (consola):  mysql -u root -p storeweb < vendedores-demo.sql
-- Antes, ajusta @company (empresa de la tienda = STORE_COMPANY_ID / la del token) y @currency (moneda de la tienda).
-- Es idempotente: si ya existen (código DEMO-...), no duplica. Para quitarlos: sección LIMPIEZA al final.
-- =============================================================================

SET @company  = 1;       -- << empresa de la tienda
SET @currency = 'COP';   -- << moneda de la tienda
SET @now = NOW(6);

-- ── Vendedores ───────────────────────────────────────────────────────────────
INSERT INTO mp_sellers (company_id, code, kind, legal_name, trade_name, doc_type, doc_number, email, phone, website, address,
                        city, description, status, status_changed_at, approved_at, approved_by, lock_version,
                        created_at, created_by, updated_at, updated_by)
SELECT @company, 'DEMO-AURORA', 'EXTERNAL', 'Maison Aurora S.A.S.', 'Maison Aurora', 'NIT', '900000001-1',
       'aurora.demo@essenza.test', '6040000001', 'https://maisonaurora.example.com', 'Cra 43A #1-50', 'Medellín',
       'Perfumería de autor hecha en Medellín. Fragancias de nicho con ingredientes colombianos.',
       'APPROVED', @now, @now, 'demo', 0, @now, 'demo', @now, 'demo'
 WHERE NOT EXISTS (SELECT 1 FROM mp_sellers WHERE company_id = @company AND code = 'DEMO-AURORA');

INSERT INTO mp_sellers (company_id, code, kind, legal_name, trade_name, doc_type, doc_number, email, phone, website, address,
                        city, description, status, status_changed_at, approved_at, approved_by, lock_version,
                        created_at, created_by, updated_at, updated_by)
SELECT @company, 'DEMO-BRUMA', 'EXTERNAL', 'Bruma Cosmética Natural S.A.S.', 'Bruma', 'NIT', '900000002-2',
       'bruma.demo@essenza.test', '6010000002', 'https://bruma.example.com', 'Calle 85 #11-20', 'Bogotá',
       'Cuidado corporal con mantecas y aceites vegetales, sin parabenos.',
       'APPROVED', @now, @now, 'demo', 0, @now, 'demo', @now, 'demo'
 WHERE NOT EXISTS (SELECT 1 FROM mp_sellers WHERE company_id = @company AND code = 'DEMO-BRUMA');

SET @aurora = (SELECT id FROM mp_sellers WHERE company_id = @company AND code = 'DEMO-AURORA');
SET @bruma  = (SELECT id FROM mp_sellers WHERE company_id = @company AND code = 'DEMO-BRUMA');

-- ── Ofertas ──────────────────────────────────────────────────────────────────
-- Aurora: los 3 primeros SKUs activos del catálogo, 3 % por debajo del precio de la tienda (compite en "Opciones de compra").
INSERT INTO mp_offers (company_id, seller_id, sku_id, product_id, sku_code, product_name, currency, price, available_quantity,
                       handling_days, item_condition, fulfillment, seller_sku, status, status_changed_at, published_at,
                       lock_version, created_at, created_by, updated_at, updated_by)
SELECT @company, @aurora, s.id_sku, p.id_product, s.code, p.name, @currency, ROUND(s.price * 0.97, -2), 12,
       2, 'NEW', 'SELLER', CONCAT('AUR-', s.id_sku), 'ACTIVE', @now, @now, 0, @now, 'demo', @now, 'demo'
  FROM product_skus s JOIN products p ON p.id_product = s.product_id
 WHERE s.deleted = 0 AND s.active = 1 AND s.price > 0 AND p.deleted = 0 AND p.status = 'ACTIVE'
   AND NOT EXISTS (SELECT 1 FROM mp_offers o WHERE o.seller_id = @aurora)  -- idempotente: solo la primera vez
 ORDER BY s.id_sku
 LIMIT 3;

-- Bruma: los 2 siguientes, al mismo precio de la tienda y con más días de alistamiento.
INSERT INTO mp_offers (company_id, seller_id, sku_id, product_id, sku_code, product_name, currency, price, available_quantity,
                       handling_days, item_condition, fulfillment, seller_sku, status, status_changed_at, published_at,
                       lock_version, created_at, created_by, updated_at, updated_by)
SELECT @company, @bruma, s.id_sku, p.id_product, s.code, p.name, @currency, s.price, 8,
       4, 'NEW', 'SELLER', CONCAT('BRU-', s.id_sku), 'ACTIVE', @now, @now, 0, @now, 'demo', @now, 'demo'
  FROM product_skus s JOIN products p ON p.id_product = s.product_id
 WHERE s.deleted = 0 AND s.active = 1 AND s.price > 0 AND p.deleted = 0 AND p.status = 'ACTIVE'
   AND NOT EXISTS (SELECT 1 FROM mp_offers o WHERE o.seller_id = @bruma)   -- idempotente: solo la primera vez
 ORDER BY s.id_sku
 LIMIT 3, 2;

SELECT m.id, m.trade_name, COUNT(o.id) AS ofertas_activas
  FROM mp_sellers m LEFT JOIN mp_offers o ON o.seller_id = m.id AND o.status = 'ACTIVE'
 WHERE m.company_id = @company AND m.code LIKE 'DEMO-%'
 GROUP BY m.id, m.trade_name;
-- Abre /es/vendedor/{id} con los ids de arriba.

-- ── LIMPIEZA (descomenta para quitar los datos de prueba) ────────────────────
-- Si ya hay pedidos con estas ofertas, ciérralas en vez de borrarlas:
--   UPDATE mp_offers SET status = 'CLOSED', status_changed_at = NOW(6), updated_at = NOW(6), updated_by = 'demo'
--    WHERE seller_id IN (SELECT id FROM mp_sellers WHERE company_id = @company AND code LIKE 'DEMO-%');
-- Sin pedidos:
--   DELETE FROM mp_offers  WHERE seller_id IN (SELECT id FROM mp_sellers WHERE company_id = @company AND code LIKE 'DEMO-%');
--   DELETE FROM mp_sellers WHERE company_id = @company AND code LIKE 'DEMO-%';
