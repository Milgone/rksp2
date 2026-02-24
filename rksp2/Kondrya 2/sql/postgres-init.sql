-- Таблица для сырых событий автомобилей в PostgreSQL
CREATE TABLE IF NOT EXISTS raw_car_events (
    id BIGSERIAL PRIMARY KEY,
    identifier VARCHAR(255) NOT NULL,
    car_number VARCHAR(20) NOT NULL,
    brand VARCHAR(100) NOT NULL,
    model VARCHAR(100) NOT NULL,
    year_of_release INT NOT NULL,
    event_date TIMESTAMP NOT NULL,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

-- Индекс для быстрого поиска по дате события
CREATE INDEX IF NOT EXISTS idx_event_date ON raw_car_events(event_date);

-- Индекс для быстрого поиска по госномеру
CREATE INDEX IF NOT EXISTS idx_car_number ON raw_car_events(car_number);
