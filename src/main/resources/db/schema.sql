PRAGMA foreign_keys = ON;

CREATE TABLE IF NOT EXISTS buildings (
    id          INTEGER PRIMARY KEY AUTOINCREMENT,
    name        TEXT    NOT NULL UNIQUE,
    address     TEXT    NOT NULL DEFAULT '',
    floors      INTEGER NOT NULL DEFAULT 1,
    description TEXT    NOT NULL DEFAULT '',
    created_at  TEXT    NOT NULL DEFAULT (date('now'))
);

CREATE TABLE IF NOT EXISTS rooms (
    id            INTEGER PRIMARY KEY AUTOINCREMENT,
    building_id   INTEGER REFERENCES buildings(id) ON DELETE SET NULL,
    room_number   TEXT    NOT NULL UNIQUE,
    room_type     TEXT    NOT NULL DEFAULT 'STUDIO',
    floor         INTEGER NOT NULL DEFAULT 1,
    area_m2       REAL    NOT NULL DEFAULT 0,
    base_price    INTEGER NOT NULL DEFAULT 0,
    max_occupants INTEGER NOT NULL DEFAULT 2,
    status        TEXT    NOT NULL DEFAULT 'AVAILABLE'
                          CHECK(status IN ('AVAILABLE','OCCUPIED','MAINTENANCE')),
    note          TEXT    NOT NULL DEFAULT ''
);

CREATE TABLE IF NOT EXISTS room_assets (
    id          INTEGER PRIMARY KEY AUTOINCREMENT,
    room_id     INTEGER NOT NULL REFERENCES rooms(id) ON DELETE CASCADE,
    asset_name  TEXT    NOT NULL,
    quantity    INTEGER NOT NULL DEFAULT 1,
    condition   TEXT    NOT NULL DEFAULT 'TOT',
    note        TEXT    NOT NULL DEFAULT '',
    created_at  TEXT    NOT NULL DEFAULT (date('now'))
);

CREATE TABLE IF NOT EXISTS tenants (
    id            INTEGER PRIMARY KEY AUTOINCREMENT,
    full_name     TEXT    NOT NULL,
    cccd          TEXT    NOT NULL UNIQUE,
    phone         TEXT    NOT NULL DEFAULT '',
    birth_date    TEXT    NOT NULL DEFAULT '',
    hometown      TEXT    NOT NULL DEFAULT '',
    license_plate TEXT    NOT NULL DEFAULT '',
    created_at    TEXT    NOT NULL DEFAULT (date('now'))
);

CREATE TABLE IF NOT EXISTS contracts (
    id             INTEGER PRIMARY KEY AUTOINCREMENT,
    room_id        INTEGER NOT NULL REFERENCES rooms(id),
    tenant_id      INTEGER NOT NULL REFERENCES tenants(id),
    start_date     TEXT    NOT NULL,
    end_date       TEXT    NOT NULL,
    agreed_price   INTEGER NOT NULL DEFAULT 0,
    deposit_amount INTEGER NOT NULL DEFAULT 0,
    num_occupants  INTEGER NOT NULL DEFAULT 1,
    status         TEXT    NOT NULL DEFAULT 'ACTIVE'
                           CHECK(status IN ('ACTIVE','EXPIRED','TERMINATED')),
    note           TEXT    NOT NULL DEFAULT ''
);

CREATE TABLE IF NOT EXISTS room_occupants (
    id            INTEGER PRIMARY KEY AUTOINCREMENT,
    contract_id   INTEGER NOT NULL REFERENCES contracts(id) ON DELETE CASCADE,
    full_name     TEXT    NOT NULL,
    cccd          TEXT    NOT NULL DEFAULT '',
    phone         TEXT    NOT NULL DEFAULT '',
    relationship  TEXT    NOT NULL DEFAULT '',
    license_plate TEXT    NOT NULL DEFAULT '',
    created_at    TEXT    NOT NULL DEFAULT (date('now'))
);

CREATE TABLE IF NOT EXISTS utility_readings (
    id             INTEGER PRIMARY KEY AUTOINCREMENT,
    room_id        INTEGER NOT NULL REFERENCES rooms(id),
    billing_month  TEXT    NOT NULL,
    old_electric   REAL    NOT NULL DEFAULT 0,
    new_electric   REAL    NOT NULL DEFAULT 0,
    old_water      REAL    NOT NULL DEFAULT 0,
    new_water      REAL    NOT NULL DEFAULT 0,
    recorded_date  TEXT    NOT NULL DEFAULT (date('now')),
    UNIQUE(room_id, billing_month)
);

CREATE TABLE IF NOT EXISTS invoices (
    id             INTEGER PRIMARY KEY AUTOINCREMENT,
    contract_id    INTEGER NOT NULL REFERENCES contracts(id),
    reading_id     INTEGER          REFERENCES utility_readings(id),
    billing_month  TEXT    NOT NULL,
    room_fee       INTEGER NOT NULL DEFAULT 0,
    electric_fee   INTEGER NOT NULL DEFAULT 0,
    water_fee      INTEGER NOT NULL DEFAULT 0,
    service_fee    INTEGER NOT NULL DEFAULT 0,
    extra_fee      INTEGER NOT NULL DEFAULT 0,
    total_amount   INTEGER NOT NULL DEFAULT 0,
    paid_amount    INTEGER NOT NULL DEFAULT 0,
    status         TEXT    NOT NULL DEFAULT 'UNPAID'
                           CHECK(status IN ('UNPAID','PARTIAL','PAID')),
    paid_date      TEXT,
    note           TEXT    NOT NULL DEFAULT '',
    UNIQUE(contract_id, billing_month)
);

CREATE TABLE IF NOT EXISTS payment_records (
    id          INTEGER PRIMARY KEY AUTOINCREMENT,
    invoice_id  INTEGER NOT NULL REFERENCES invoices(id) ON DELETE RESTRICT,
    amount      INTEGER NOT NULL CHECK(amount > 0),
    payment_date TEXT NOT NULL,
    note        TEXT NOT NULL DEFAULT '',
    source      TEXT NOT NULL DEFAULT 'PAYMENT' CHECK(source IN ('PAYMENT','DEPOSIT_OFFSET','MIGRATION')),
    created_at  TEXT NOT NULL DEFAULT (datetime('now'))
);

CREATE TABLE IF NOT EXISTS invoice_adjustments (
    id INTEGER PRIMARY KEY AUTOINCREMENT,
    invoice_id INTEGER NOT NULL REFERENCES invoices(id) ON DELETE RESTRICT,
    old_extra_fee INTEGER NOT NULL,
    new_extra_fee INTEGER NOT NULL,
    old_total INTEGER NOT NULL,
    new_total INTEGER NOT NULL,
    note TEXT NOT NULL DEFAULT '',
    created_at TEXT NOT NULL DEFAULT (datetime('now'))
);

CREATE TABLE IF NOT EXISTS termination_settlements (
    contract_id INTEGER PRIMARY KEY REFERENCES contracts(id) ON DELETE RESTRICT,
    deposit_amount INTEGER NOT NULL,
    debt_at_termination INTEGER NOT NULL,
    deposit_offset INTEGER NOT NULL,
    refund_amount INTEGER NOT NULL,
    remaining_debt INTEGER NOT NULL,
    termination_date TEXT NOT NULL,
    note TEXT NOT NULL DEFAULT '',
    created_at TEXT NOT NULL DEFAULT (datetime('now'))
);

CREATE TABLE IF NOT EXISTS settings (
    key         TEXT PRIMARY KEY,
    value       TEXT NOT NULL,
    description TEXT NOT NULL DEFAULT ''
);

INSERT OR IGNORE INTO settings(key, value, description) VALUES
    ('electric_unit_price', '3800',    'Đơn giá điện (đồng/kWh)'),
    ('water_calc_mode',     'BY_METER','Cách tính tiền nước: BY_METER hoặc BY_PERSON'),
    ('water_unit_price',    '25000',   'Đơn giá nước (đồng/m3 hoặc đồng/người)'),
    ('wifi_fee',            '100000',  'Phí wifi mỗi phòng (đồng)'),
    ('trash_fee',           '30000',   'Phí rác mỗi người (đồng)'),
    ('parking_fee',         '100000',  'Phí đỗ xe mỗi người (đồng)'),
    ('app_theme',           'LIGHT',   'Giao diện ứng dụng: LIGHT hoặc DARK');
