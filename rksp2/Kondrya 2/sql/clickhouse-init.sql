-- Таблица для агрегатов событий автомобилей в ClickHouse
CREATE TABLE IF NOT EXISTS events_db.car_events_aggregates (
    record_date_time DateTime NOT NULL,
    event_count UInt64 NOT NULL
) ENGINE = MergeTree()
ORDER BY record_date_time;
