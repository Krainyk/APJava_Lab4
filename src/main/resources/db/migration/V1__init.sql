CREATE TABLE clients (
    id uuid PRIMARY KEY,
    dtype varchar NOT NULL,
    name varchar NOT NULL,
    phone varchar NOT NULL,
    company_name varchar,
    parts_discount numeric(5,2),
    labor_discount numeric(5,2),
    CONSTRAINT chk_parts_discount CHECK (parts_discount IS NULL OR (parts_discount >= 0 AND parts_discount <= 100)),
    CONSTRAINT chk_labor_discount CHECK (labor_discount IS NULL OR (labor_discount >= 0 AND labor_discount <= 100))
);

CREATE TABLE cars (
    id uuid PRIMARY KEY,
    vin varchar UNIQUE NOT NULL,
    brand varchar NOT NULL,
    model varchar NOT NULL,
    year int NOT NULL,
    owner_id uuid NOT NULL,
    CONSTRAINT fk_cars_owner FOREIGN KEY (owner_id) REFERENCES clients(id)
);

CREATE TABLE mechanics (
    id uuid PRIMARY KEY,
    name varchar NOT NULL,
    specialization varchar NOT NULL
);

CREATE TABLE repair_orders (
    id uuid PRIMARY KEY,
    car_id uuid NOT NULL,
    mechanic_id uuid,
    status varchar NOT NULL,
    final_price numeric(12,2),
    completed_at timestamp,
    CONSTRAINT fk_orders_car FOREIGN KEY (car_id) REFERENCES cars(id),
    CONSTRAINT fk_orders_mechanic FOREIGN KEY (mechanic_id) REFERENCES mechanics(id),
    CONSTRAINT chk_final_price CHECK (final_price IS NULL OR final_price >= 0)
);

CREATE TABLE jobs (
    id uuid PRIMARY KEY,
    order_id uuid NOT NULL,
    description varchar NOT NULL,
    parts_price numeric(12,2) NOT NULL,
    labor_price numeric(12,2) NOT NULL,
    completed boolean NOT NULL DEFAULT false,
    CONSTRAINT fk_jobs_order FOREIGN KEY (order_id) REFERENCES repair_orders(id),
    CONSTRAINT chk_parts_price CHECK (parts_price >= 0),
    CONSTRAINT chk_labor_price CHECK (labor_price >= 0)
);

CREATE INDEX idx_cars_owner_id ON cars(owner_id);
CREATE INDEX idx_repair_orders_car_id ON repair_orders(car_id);
CREATE INDEX idx_repair_orders_mechanic_id ON repair_orders(mechanic_id);
CREATE INDEX idx_jobs_order_id ON jobs(order_id);
