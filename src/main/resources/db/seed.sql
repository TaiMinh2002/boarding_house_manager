-- Seed data - only run when rooms table is empty (checked in DatabaseManager)

-- 2 tòa nhà chung cư mini mẫu
INSERT INTO buildings (id, name, address, floors, description) VALUES
    (1, 'Tòa A (Sky Garden)', '123 Nguyễn Trãi, Q.5, TP.HCM', 5, 'Tòa nhà căn hộ dịch vụ cao cấp, thang máy, bảo vệ 24/7'),
    (2, 'Tòa B (Green House)', '456 Trần Phú, Q.5, TP.HCM', 4, 'Chung cư mini có ban công thoáng mát, camera an ninh');

-- Căn hộ: 5 OCCUPIED, 2 AVAILABLE, 1 MAINTENANCE
INSERT INTO rooms (id, building_id, room_number, room_type, floor, area_m2, base_price, max_occupants, status, note) VALUES
    (1, 1, '101', 'STUDIO', 1, 25.0, 3000000, 2, 'OCCUPIED',    'Căn hộ tiêu chuẩn tầng 1'),
    (2, 1, '102', 'STUDIO', 1, 20.0, 2500000, 1, 'AVAILABLE',   'Căn hộ đơn tầng 1'),
    (3, 1, '103', '1PN',    1, 25.0, 3000000, 2, 'MAINTENANCE', 'Đang sửa chữa hệ thống điện'),
    (4, 1, '201', '1PN',    2, 25.0, 3500000, 2, 'OCCUPIED',    'Căn 1 phòng ngủ tầng 2'),
    (5, 1, '202', '2PN',    2, 30.0, 4000000, 3, 'AVAILABLE',   'Căn 2 phòng ngủ tầng 2'),
    (6, 2, '203', 'STUDIO', 2, 25.0, 3500000, 2, 'OCCUPIED',    'Căn Studio Tòa B'),
    (7, 2, '301', 'DUPLEX', 3, 35.0, 4500000, 3, 'OCCUPIED',    'Căn Duplex VIP tầng 3'),
    (8, 2, '302', '2PN',    3, 25.0, 3500000, 2, 'OCCUPIED',    'Căn hộ tiêu chuẩn tầng 3');

-- Trang thiết bị & nội thất gắn với từng căn hộ
INSERT INTO room_assets (room_id, asset_name, quantity, condition, note) VALUES
    (1, 'Điều hòa Daikin 9000BTU', 1, 'TOT', 'Mới bảo dưỡng'),
    (1, 'Tủ lạnh Panasonic 180L', 1, 'TOT', ''),
    (1, 'Bình nóng lạnh Rossi 20L', 1, 'TOT', ''),
    (1, 'Giường ngủ gỗ sồi 1m6', 1, 'TOT', ''),
    (1, 'Khóa vân tay thông minh', 1, 'TOT', 'Pin tốt'),
    (4, 'Điều hòa Panasonic', 1, 'TOT', ''),
    (4, 'Tủ lạnh Toshiba', 1, 'TOT', ''),
    (7, 'Điều hòa 2 chiều', 2, 'TOT', 'Phòng khách + phòng ngủ');

-- Cư dân: 5 khách đại diện hợp đồng
INSERT INTO tenants (id, full_name, cccd, phone, birth_date, hometown, license_plate, created_at) VALUES
    (1, 'Nguyễn Văn An',  '001090001234', '0901234567', '1995-03-15', 'Hà Nội',       '30A-12345', '2026-01-01'),
    (2, 'Trần Thị Bình',  '001090005678', '0912345678', '1998-07-22', 'Nam Định',     '17B-56789', '2026-03-01'),
    (3, 'Lê Văn Cường',   '001090009012', '0923456789', '1993-11-08', 'Thanh Hóa',   '36C-90123', '2026-06-01'),
    (4, 'Phạm Thị Dung',  '001090003456', '0934567890', '2000-01-30', 'Nghệ An',     '37D-34567', '2026-05-01'),
    (5, 'Hoàng Văn Em',   '001090007890', '0945678901', '1997-05-14', 'Hải Phòng',   '15E-78901', '2026-09-01');

-- Contracts: 5 hợp đồng ACTIVE
INSERT INTO contracts (id, room_id, tenant_id, start_date, end_date, agreed_price, deposit_amount, num_occupants, status, note) VALUES
    (1, 1, 1, '2026-01-01', '2026-12-31', 3000000, 6000000, 2, 'ACTIVE', 'Hợp đồng 1 năm'),
    (2, 4, 2, '2026-03-01', '2026-12-31', 3500000, 7000000, 1, 'ACTIVE', 'Hợp đồng 1 năm'),
    (3, 6, 3, '2026-06-01', '2026-11-30', 3500000, 7000000, 2, 'ACTIVE', 'Hợp đồng 6 tháng'),
    (4, 7, 4, '2026-05-01', '2026-12-31', 4500000, 9000000, 3, 'ACTIVE', 'Phòng VIP 3 người'),
    (5, 8, 5, '2026-09-01', '2027-02-28', 3500000, 7000000, 2, 'ACTIVE', 'Hợp đồng 6 tháng');

-- Cư dân ở ghép gắn với hợp đồng
INSERT INTO room_occupants (contract_id, full_name, cccd, phone, relationship, license_plate) VALUES
    (1, 'Trần Văn Bình', '001099009988', '0919888777', 'Bạn ở ghép', '29B1-12345'),
    (4, 'Phạm Quỳnh Nga', '001098007766', '0938777666', 'Vợ/Chồng', '30E2-56789');

-- Utility readings: chỉ số tháng 2026-10
INSERT INTO utility_readings (id, room_id, billing_month, old_electric, new_electric, old_water, new_water, recorded_date) VALUES
    (1, 1, '2026-10', 1200, 1285, 45, 52, '2026-10-31'),
    (2, 4, '2026-10', 850,  920,  30, 36, '2026-10-31'),
    (3, 6, '2026-10', 1050, 1130, 38, 46, '2026-10-31'),
    (4, 7, '2026-10', 1500, 1620, 55, 68, '2026-10-31'),
    (5, 8, '2026-10', 750,  820,  25, 32, '2026-10-31');

-- Invoices tháng 2026-10
INSERT INTO invoices (id, contract_id, reading_id, billing_month, room_fee, electric_fee, water_fee, service_fee, extra_fee, total_amount, paid_amount, status, paid_date, note) VALUES
    (1, 1, 1, '2026-10', 3000000, 323000, 175000, 360000, 0, 3858000, 3858000, 'PAID',    '2026-11-05', ''),
    (2, 2, 2, '2026-10', 3500000, 266000, 150000, 230000, 0, 4146000, 2000000, 'PARTIAL', '2026-11-08', 'Đóng một phần'),
    (3, 3, 3, '2026-10', 3500000, 304000, 200000, 360000, 0, 4364000, 0,       'UNPAID',  NULL,         ''),
    (4, 4, 4, '2026-10', 4500000, 456000, 325000, 490000, 0, 5771000, 5771000, 'PAID',    '2026-11-03', ''),
    (5, 5, 5, '2026-10', 3500000, 266000, 175000, 360000, 0, 4301000, 0,       'UNPAID',  NULL,         '');
