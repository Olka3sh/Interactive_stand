-- 1. Справочник заказчиков
CREATE TABLE customer (
    id_customer SERIAL PRIMARY KEY,
    name VARCHAR(100) NOT NULL,
    inn VARCHAR(12) NOT NULL UNIQUE,
    contact_person VARCHAR(100),
    phone VARCHAR(20),
    email VARCHAR(50)
);

-- 2. Справочник сотрудников
CREATE TABLE employee (
    id_employee SERIAL PRIMARY KEY,
    full_name VARCHAR(150) NOT NULL,
    position VARCHAR(50) NOT NULL,
    phone VARCHAR(20),
    email VARCHAR(50),
    hire_date DATE NOT NULL
);

-- 3. Справочник компонентов
CREATE TABLE component (
    id_component SERIAL PRIMARY KEY,
    name VARCHAR(100) NOT NULL,
    type VARCHAR(50) NOT NULL,
    unit VARCHAR(20) NOT NULL,
    price_per_unit NUMERIC(12,2) NOT NULL CHECK (price_per_unit >= 0),
    stock_quantity INT NOT NULL CHECK (stock_quantity >= 0)
);

-- 4. Производственный заказ
CREATE TABLE production_order (
    id_order SERIAL PRIMARY KEY,
    id_customer INT NOT NULL REFERENCES customer(id_customer) ON DELETE RESTRICT,
    created_date DATE NOT NULL,
    finish_date DATE NOT NULL,
    status VARCHAR(30) NOT NULL CHECK (status IN 
        ('Зарегистрирован','В производстве','Готов к отгрузке','Закрыт')),
    total_cost NUMERIC(12,2) DEFAULT 0.00,
    description TEXT
);

-- 5. Спецификация заказа (связующая таблица для разрешения связи многие ко многим между order и component)
CREATE TABLE order_component (
    id_order INT REFERENCES production_order(id_order) ON DELETE CASCADE,
    id_component INT REFERENCES component(id_component) ON DELETE RESTRICT,
    quantity INT NOT NULL CHECK (quantity > 0),
    cost NUMERIC(12,2) NOT NULL,
    PRIMARY KEY (id_order, id_component)
);

-- 6. Технологическая операция
CREATE TABLE operation (
    id_operation SERIAL PRIMARY KEY,
    id_order INT NOT NULL REFERENCES production_order(id_order) ON DELETE CASCADE,
    id_employee INT NOT NULL REFERENCES employee(id_employee) ON DELETE RESTRICT,
    name VARCHAR(100) NOT NULL,
    start_date TIMESTAMP,
    end_date TIMESTAMP,
    status VARCHAR(30) NOT NULL CHECK (status IN 
        ('Запланирована','В работе','Завершена')),
    hours NUMERIC(5,2)
);

-- 7. Журнал дефектов ОТК
CREATE TABLE defect (
    id_defect SERIAL PRIMARY KEY,
    id_operation INT NOT NULL REFERENCES operation(id_operation) ON DELETE CASCADE,
    id_employee INT NOT NULL REFERENCES employee(id_employee) ON DELETE RESTRICT,
    description TEXT NOT NULL,
    severity VARCHAR(30) NOT NULL CHECK (severity IN 
        ('Критический','Значительный','Незначительный')),
    type VARCHAR(20) NOT NULL CHECK (type IN ('hardware','software')),
    found_date DATE NOT NULL,
    fixed_date DATE,
    status VARCHAR(20) NOT NULL CHECK (status IN ('Открыт','Устранён'))
);

-- Индексы
-- 1. production_order.id_customer
CREATE INDEX idx_order_customer ON production_order(id_customer);

-- 2. defect.type
CREATE INDEX idx_defect_type ON defect(type);

-- 3. defect.id_operation
CREATE INDEX idx_defect_operation ON defect(id_operation);