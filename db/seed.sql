-- Заказчики (2 записи)
INSERT INTO customer (id_customer, name, inn, contact_person, phone, email) VALUES
(1, 'ООО ЭкспоДизайн', '7701234567', 'Иванов И.И.', '+7 (495) 111-22-33', 'ivanov@expodesign.ru'),
(2, 'ПАО ТехноФорум', '7709876543', 'Петрова А.С.', '+7 (495) 444-55-66', 'petrova@technoforum.ru');

-- Сотрудники (2 записи)
INSERT INTO employee (id_employee, full_name, position, phone, email, hire_date) VALUES
(1, 'Сидоров С.С.', 'Конструктор', '+79001112233', 'sidorov@mail.ru', '2023-05-10'),
(2, 'Кузнецов К.К.', 'Специалист ОТК', '+79004445566', 'kuznetsov@mail.ru', '2024-01-15');

-- Комплектующие (5 записей)
INSERT INTO component (id_component, name, type, unit, price_per_unit, stock_quantity) VALUES
(101, 'Сенсорная панель 55"', 'Электроника', 'шт.', 45000.00, 5),
(102, 'Вычислительный модуль Core i5', 'Электроника', 'шт.', 38000.00, 8),
(103, 'Блок питания 500W', 'Электроника', 'шт.', 4500.00, 15),
(104, 'Профиль алюминиевый', 'Конструктив', 'м', 1200.00, 30),
(105, 'Контроллер подсветки', 'Электроника', 'шт.', 3100.00, 2);

-- Производственные заказы (2 записи)
INSERT INTO production_order (id_order, id_customer, created_date, finish_date, status, total_cost, description) VALUES
(1, 1, '2026-10-10', '2026-10-25', 'В производстве', 0.00, 'Информационный сенсорный киоск'),
(2, 2, '2026-10-12', '2026-10-28', 'Зарегистрирован', 0.00, 'Двусторонний выставочный стенд с интерактивной витриной');

-- Спецификации заказов (6 позиций)
INSERT INTO order_component (id_order, id_component, quantity, cost) VALUES
(1, 101, 2, 0.00),
(1, 102, 2, 0.00),
(1, 104, 10, 0.00),
(2, 101, 4, 0.00),
(2, 103, 4, 0.00),
(2, 105, 2, 0.00);

-- Технологические операции (1 запись)
INSERT INTO operation (id_operation, id_order, id_employee, name, start_date, end_date, status, hours) VALUES
(1, 1, 2, 'Приёмочные испытания', '2026-10-20 09:00:00', '2026-10-20 18:00:00', 'Завершена', 8.0);

-- Дефекты ОТК (4 записи: 2 hardware, 2 software)
INSERT INTO defect (id_defect, id_operation, id_employee, description, severity, type, found_date, fixed_date, status) VALUES
(1, 1, 2, 'Люфт крепления экрана', 'Критический', 'hardware', '2026-10-20', '2026-10-21', 'Устранён'),
(2, 1, 2, 'Зависание цикла автозапуска', 'Значительный', 'software', '2026-10-20', '2026-10-21', 'Устранён'),
(3, 1, 2, 'Повреждение изоляции шлейфа', 'Незначительный', 'hardware', '2026-10-21', '2026-10-21', 'Устранён'),
(4, 1, 2, 'Ошибка отрисовки шрифта в меню', 'Незначительный', 'software', '2026-10-21', NULL, 'Открыт');

SELECT setval('customer_id_customer_seq', (SELECT MAX(id_customer) FROM customer));
SELECT setval('employee_id_employee_seq', (SELECT MAX(id_employee) FROM employee));
SELECT setval('component_id_component_seq', (SELECT MAX(id_component) FROM component));
SELECT setval('production_order_id_order_seq', (SELECT MAX(id_order) FROM production_order));
SELECT setval('operation_id_operation_seq', (SELECT MAX(id_operation) FROM operation));
SELECT setval('defect_id_defect_seq', (SELECT MAX(id_defect) FROM defect));