--Проверка алгоритма 1
SELECT 
    c.id_component,
    c.name,
    c.stock_quantity,
    COALESCE(SUM(oc.quantity), 0) AS required,
    c.stock_quantity - COALESCE(SUM(oc.quantity), 0) AS balance
FROM component c
LEFT JOIN order_component oc ON c.id_component = oc.id_component
GROUP BY c.id_component, c.name, c.stock_quantity
ORDER BY c.id_component;

--Проверка алгоритма 2
SELECT 
    type,
    COUNT(*) AS count,
    ROUND(COUNT(*)::numeric / (SELECT COUNT(*) FROM defect) * 100, 2) AS percentage
FROM defect
GROUP BY type
ORDER BY type;

--Проверка алгоритма 3
INSERT INTO production_order
    (id_customer, created_date, finish_date, status, total_cost, description)
SELECT
    2,
    DATE '2026-10-12',
    (DATE '2026-10-12' + INTERVAL '16 days')::date,   -- finish_date = created_date + plannedDays
    'Зарегистрирован',
    0.00,
    'Двусторонний выставочный стенд с интерактивной витриной'
WHERE EXISTS (SELECT 1 FROM customer WHERE id_customer = 2)
RETURNING id_order, id_customer, created_date, finish_date, status, description;

--Заказы без спецификации
SELECT po.id_order, po.description
FROM production_order po
LEFT JOIN order_component oc ON po.id_order = oc.id_order
WHERE oc.id_order IS NULL;

-- Проверка открытых дефектов
SELECT d.id_defect, d.description, d.status, d.found_date
FROM defect d
WHERE d.status = 'Открыт' AND d.fixed_date IS NULL;

--Проверка заказов
SELECT 
    po.id_order,
    c.name AS customer_name,
    po.status,
    po.total_cost,
    COUNT(oc.id_component) AS items_count
FROM production_order po
JOIN customer c ON po.id_customer = c.id_customer
LEFT JOIN order_component oc ON po.id_order = oc.id_order
GROUP BY po.id_order, c.name, po.status, po.total_cost
ORDER BY po.id_order;