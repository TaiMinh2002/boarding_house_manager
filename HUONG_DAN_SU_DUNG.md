# 🏢 SỔ TAY HƯỚNG DẪN SỬ DỤNG
# PHẦN MỀM QUẢN LÝ CHUỖI CHUNG CƯ MINI & CĂN HỘ DỊCH VỤ (v2.0)

---

## 📌 MỤC LỤC
1. [Khởi động ứng dụng](#1-khởi-động-ứng-dụng)
2. [Bước 1: Cấu hình đơn giá dịch vụ & hệ thống](#2-bước-1-cấu-hình-đơn-giá-dịch-vụ--hệ-thống)
3. [Bước 2: Khai báo Quản lý Tòa nhà (Đa tòa nhà)](#3-bước-2-khai-báo-quản-lý-tòa-nhà-đa-tòa-nhà)
4. [Bước 3: Khai báo Căn hộ / Phòng & Quản lý Trang thiết bị](#4-bước-3-khai-báo-căn-hộ--phòng--quản-lý-trang-thiết-bị)
   - [3.1. Thêm mới căn hộ & phân loại phòng](#31-thêm-mới-căn-hộ--phân-loại-phòng)
   - [3.2. Quản lý danh mục trang thiết bị & nội thất](#32-quản-lý-danh-mục-trang-thiết-bị--nội-thất)
5. [Bước 4: Khai báo Danh mục Cư dân](#5-bước-4-khai-báo-danh-mục-cư-dân)
6. [Bước 5: Lập Hợp đồng thuê & Quản lý Cư dân ở ghép](#6-bước-5-lập-hợp-đồng-thuê--quản-lý-cư-dân-ở-ghép)
   - [5.1. Lập hợp đồng thuê căn hộ](#51-lập-hợp-đồng-thuê-căn-hộ)
   - [5.2. Quản lý danh sách cư dân ở ghép (CCCD, SĐT, biển số xe)](#52-quản-lý-danh-sách-cư-dân-ở-ghép-cccd-sđt-biển-số-xe)
7. [Bước 6: Quy trình chốt tiền hàng tháng (Điện, Nước & Hóa đơn)](#7-bước-6-quy-trình-chốt-tiền-hàng-tháng-điện-nước--hóa-đơn)
   - [6.1. Chốt chỉ số điện nước](#61-chốt-chỉ-số-điện-nước)
   - [6.2. Sinh hóa đơn hàng loạt](#62-sinh-hóa-đơn-hàng-loạt)
   - [6.3. Thu tiền & Điều chỉnh phụ thu](#63-thu-tiền--điều-chỉnh-phụ-thu)
   - [6.4. Xuất phiếu báo tiền phòng ra file PDF](#64-xuất-phiếu-báo-tiền-phòng-ra-file-pdf)
8. [Bước 7: Nghiệp vụ Gia hạn & Thanh lý trả phòng](#8-bước-7-nghiệp-vụ-gia-hạn--thanh-lý-trả-phòng)
   - [7.1. Gia hạn hợp đồng](#71-gia-hạn-hợp-đồng)
   - [7.2. Thanh lý trả phòng & Quyết toán đối soát cọc/nợ](#72-thanh-lý-trả-phòng--quyết-toán-đối-soát-cọcnợ)
9. [Bước 8: Màn hình Dashboard Tổng quan & Báo cáo Excel](#9-bước-8-màn-hình-dashboard-tổng-quan--báo-cáo-excel)
   - [8.1. Dashboard chỉ số kinh doanh](#81-dashboard-chỉ-số-kinh-doanh)
   - [8.2. Xuất báo cáo doanh thu tài chính Excel (.xlsx)](#82-xuất-báo-cáo-doanh-thu-tài-chính-excel-xlsx)
10. [Bước 9: Nhập dữ liệu hàng loạt từ file Excel (.xlsx / .xls)](#10-bước-9-nhập-dữ-liệu-hàng-loạt-từ-file-excel-xlsx--xls)
11. [Bước 10: Đổi giao diện Sáng/Tối & Sao lưu/Khôi phục CSDL](#11-bước-10-đổi-giao-diện-sángtối--sao-lưukhôi-phục-csdl)

---

## 1. KHỞI ĐỘNG ỨNG DỤNG

Mở cửa sổ **Terminal** trên máy tính, di chuyển vào thư mục dự án và chạy lệnh:

```bash
mvn compile exec:java
```

Phần mềm sẽ tự động kiểm tra cơ sở dữ liệu SQLite tại `data/boarding_house.db`, tự động cập nhật các bảng mới và mở cửa sổ ứng dụng.

---

## 2. BƯỚC 1: CẤU HÌNH ĐƠN GIÁ DỊCH VỤ & HỆ THỐNG

1. Trên menu Sidebar bên trái, nhấp chọn **`⚙️ Báo cáo & Cài đặt`**.
2. Chọn tab **`⚙️ Đơn giá & Hệ thống`**.
3. Cập nhật các mức giá theo thực tế tại chuỗi tòa nhà:
   - **Đơn giá điện (VNĐ/kWh):** Ví dụ `3800` hoặc `4000`.
   - **Cách tính tiền nước:**
     - `Theo đồng hồ đo nước (m³)`: Tính theo số khối tiêu thụ thực tế ($m^3$).
     - `Theo số lượng người ở`: Tính khoán tiền nước theo đầu người.
   - **Đơn giá nước (VNĐ/m³ hoặc người):** Ví dụ `25.000` (theo đồng hồ) hoặc `100.000` (theo người).
   - **Phí Wifi (VNĐ/căn/tháng):** Mặc định `100.000`.
   - **Phí vệ sinh, rác (VNĐ/người/tháng):** Mặc định `30.000`.
   - **Phí gửi xe (VNĐ/người/tháng):** Mặc định `100.000`.
4. Nhấp nút **`💾 Lưu cài đặt đơn giá`**.

---

## 3. BƯỚC 2: KHAI BÁO QUẢN LÝ TÒA NHÀ & TỰ ĐỘNG KHỞI TẠO CĂN HỘ (ĐA TÒA NHÀ)

Tính năng **Đa tòa nhà & Tự động tạo căn hộ** cho phép bạn quản lý nhiều tòa chung cư mini hoặc nhiều cơ sở căn hộ dịch vụ và tự động sinh toàn bộ phòng/căn hộ theo số tầng trong chớp mắt:

### 2.1. Thêm mới tòa nhà kèm tự động tạo danh sách căn hộ
1. Nhấp vào mục **`🏢 Quản lý Tòa nhà`** trên menu bên trái.
2. Bấm nút **`+ Thêm tòa nhà`**:
   - **Tên tòa nhà:** Nhập tên định danh (Ví dụ: `Chung cư mini Cầu Giấy Home`, `Căn hộ dịch vụ Mỹ Đình Residence`). Tên không được trùng nhau.
   - **Địa chỉ:** Địa chỉ thực tế của tòa nhà (hỗ trợ nhập dài tự xuống dòng).
   - **Số tầng:** Tổng số tầng của tòa nhà (Ví dụ: `6` hoặc `7`).
   - **Mô tả / Tiện ích:** Tiện ích chung của tòa.
   - **⚡ Tự động tạo danh sách căn hộ cho tòa nhà (Mặc định bật):**
     - **Số căn mỗi tầng:** Ví dụ `4` căn/tầng.
     - **Tiền tố căn hộ (tùy chọn):** Ví dụ nhập `A` (sẽ tạo `A101`, `A102`...), nhập `P.` (sẽ tạo `P.101`...), hoặc để trống (sẽ tạo `101`, `102`...).
     - **Loại căn hộ:** `Studio`, `1 Phòng ngủ`, `2 Phòng ngủ`, `Duplex`.
     - **Giá thuê mặc định:** Ví dụ `3.500.000 đ`.
     - **Diện tích TB (m²):** Ví dụ `25.0`.
     - **Dòng xem trước trực tiếp:** Phần mềm tự động tính toán và hiển thị: `👉 Sẽ tạo: 24 căn hộ (6 tầng × 4 căn/tầng, từ 101 đến 604)`.
   - Bấm **`Lưu`**: Tòa nhà cùng 24 căn hộ được tạo ngay lập tức, cột **Số căn hộ** cập nhật thành `24 căn`.

### 2.2. Khởi tạo căn hộ theo tầng cho tòa nhà đã có sẵn (hoặc đang có 0 căn)
Nếu bạn đã có sẵn tòa nhà (như các tòa mới tạo chưa có căn hộ):
1. Nhấp chọn tòa nhà trong bảng danh sách.
2. Bấm nút **`⚡ Khởi tạo căn hộ`** trên thanh công cụ (hoặc nhấp chuột phải chọn **`⚡ Khởi tạo căn hộ theo tầng`**).
3. Hộp thoại thông minh mở ra:
   - Hiển thị tên tòa nhà, số tầng thiết kế, số căn hiện có.
   - Cho phép điều chỉnh: Số tầng, Số căn mỗi tầng, Tiền tố mã căn, Loại căn hộ, Giá thuê và Diện tích.
   - Xem trước mã căn từ đầu đến cuối.
4. Bấm **`⚡ Khởi tạo ngay`**: Tất cả các căn hộ được tự động sinh và liên kết trực tiếp vào tòa nhà đó. Cột **Số căn hộ** lập tức nhảy số chính xác!

### 2.3. Các thao tác quản lý khác
- Cột **"Số căn hộ"** tự động thống kê số lượng căn hộ trực thuộc tòa nhà đó.
- Nhấp đúp vào dòng hoặc chọn dòng rồi bấm **`✎ Sửa`** để sửa thông tin tòa nhà.
- Bấm **`✕ Xóa`**: Hệ thống có cơ chế bảo vệ an toàn, chỉ cho phép xóa tòa nhà khi tòa đó **chưa có căn hộ nào trực thuộc**.
- Bấm **`📥 Nhập Excel`**: Nhập hàng loạt tòa nhà từ tệp bảng tính `.xlsx` / `.xls`.

---

## 4. BƯỚC 3: KHAI BÁO CĂN HỘ / PHÒNG & QUẢN LÝ TRANG THIẾT BỊ

### 3.1. Thêm mới căn hộ & phân loại phòng
1. Nhấp vào mục **`🏠 Quản lý Căn hộ`** trên menu bên trái.
2. Bấm nút **`+ Thêm căn hộ`**:
   - **Tòa nhà:** Chọn tòa nhà trực thuộc từ danh sách dropdown.
   - **Mã căn hộ:** Mã số phòng (Ví dụ: `A101`, `102`, `B201`...). Mã không được trùng.
   - **Loại căn hộ:** Chọn loại hình:
     - `Studio` (Căn hộ mini 1 không gian khép kín)
     - `1 Phòng ngủ` (1PN + 1PK)
     - `2 Phòng ngủ` (2PN rộng rãi cho gia đình)
     - `Duplex` (Căn hộ gác lửng thông tầng)
     - `Penthouse` (Căn hộ áp mái cao cấp)
   - **Tầng:** Số tầng đặt căn hộ.
   - **Diện tích (m²):** Ví dụ `28.0` hoặc `45.0`.
   - **Giá thuê cơ bản (VNĐ):** Mức giá niêm yết (tự động phân cách hàng nghìn, ví dụ: `4.500.000 đ`).
   - **Số người ở tối đa:** Sức chứa tối đa (Ví dụ: `2` hoặc `4`).
   - **Trạng thái:** `Trống`, `Đang thuê` hoặc `Bảo trì`.
   - **Ghi chú:** Thông tin thêm.
   - Bấm **`Lưu`**.
3. **Bộ lọc thông minh trên thanh công cụ:**
   - Lọc theo **Tòa nhà** (Xem toàn bộ hoặc riêng từng tòa).
   - Lọc theo **Tầng**.
   - Lọc theo **Trạng thái** (Trống / Đang thuê / Bảo trì).
   - Tìm kiếm nhanh theo mã căn hộ.
   - Chuyển đổi giữa chế độ **⊞ Lưới thẻ màu sắc trực quan** và **☰ Danh sách bảng chi tiết có đường kẻ phân tách rõ ràng**.

### 3.2. Quản lý danh mục trang thiết bị & nội thất
Mỗi căn hộ dịch vụ đều có trang thiết bị bàn giao cho khách thuê:
1. Tại màn hình Căn hộ, chọn một căn và bấm nút **`🛋 Trang thiết bị`** (hoặc nhấp chuột phải $\rightarrow$ chọn *`🛋 Quản lý trang thiết bị`*).
2. Hộp thoại trang thiết bị mở ra hiển thị danh sách toàn bộ nội thất của căn hộ đó:
   - Bấm **`+ Thêm thiết bị`**:
     - **Tên thiết bị:** Có sẵn danh mục gợi ý phong phú (*Điều hòa, Tủ lạnh, Bình nóng lạnh, Giường ngủ, Tủ quần áo, Bàn làm việc, Máy giặt, Bếp từ, Lò vi sóng, Smart TV, Khóa vân tay...*) hoặc bạn có thể tự gõ tên mới.
     - **Số lượng:** Ví dụ `1` hoặc `2`.
     - **Tình trạng:** `Tốt`, `Khá`, `Cần sửa`, `Hỏng`.
     - **Ghi chú:** Đời máy, hạn bảo hành, tình trạng bàn giao.
   - Bấm **`✎ Sửa`** để cập nhật khi bảo trì hoặc thay mới thiết bị.
   - Bấm **`✕ Xóa`** khi thanh lý thiết bị cũ.

---

## 5. BƯỚC 4: KHAI BÁO DANH MỤC CƯ DÂN

1. Nhấp vào mục **`👤 Quản lý Cư dân`**.
2. Bấm nút **`+ Thêm cư dân`**:
   - **Họ và tên:** Tên đầy đủ (Ví dụ: `Nguyễn Văn An`).
   - **CCCD/CMND:** Bắt buộc nhập đúng chuẩn 9 hoặc 12 số (hệ thống kiểm tra trùng lặp).
   - **Số điện thoại:** Dùng để liên hệ.
   - **Ngày sinh (dd/MM/yyyy):** Định dạng chuẩn Việt Nam (Ví dụ: `15/03/1995`).
   - **Quê quán:** Nơi thường trú trên CCCD.
   - **Biển số xe:** Biển số phương tiện đăng ký gửi xe (Ví dụ: `30A-12345`).
   - Bấm **`Lưu`**.
3. Ô tìm kiếm trực tiếp cho phép tìm tức thì theo Tên, SĐT, CCCD hoặc Biển số xe.

---

## 6. BƯỚC 5: LẬP HỢP ĐỒNG THUÊ & QUẢN LÝ CƯ DÂN Ở GHÉP

### 5.1. Lập hợp đồng thuê căn hộ
1. Nhấp vào mục **`📄 Hợp đồng thuê`**.
2. Bấm nút **`+ Lập hợp đồng mới`**:
   - **Chọn căn hộ trống:** Hệ thống chỉ hiển thị các căn đang có trạng thái `Trống` (kèm tên tòa nhà).
   - **Cư dân đại diện:** Chọn người đứng tên hợp đồng (có thể bấm nút `+ Mới` bên cạnh để thêm nhanh).
   - **Ngày bắt đầu & Ngày kết thúc:** Định dạng `dd/MM/yyyy`.
   - **Giá thuê thỏa thuận:** Tự động lấy giá niêm yết của căn hộ, tự format phân cách hàng nghìn.
   - **Tiền đặt cọc:** Mặc định gợi ý 2 tháng tiền thuê.
   - **Số người ở:** Nhập số người thực tế.
   - Bấm **`Lập hợp đồng`**.
3. Căn hộ tự động chuyển sang trạng thái **`Đang thuê`** (màu xanh dương).

### 5.2. Quản lý danh sách cư dân ở ghép (CCCD, SĐT, biển số xe)
Trong căn hộ dịch vụ và chung cư mini, ngoài người đứng tên hợp đồng thường có bạn cùng phòng, người thân hoặc vợ/chồng ở cùng:
1. Tại bảng hợp đồng, chọn một hợp đồng đang có hiệu lực.
2. Bấm nút **`👥 Người ở ghép`** trên thanh công cụ (hoặc nhấp chuột phải $\rightarrow$ chọn *`👥 Danh sách người ở ghép`*).
3. Hộp thoại quản lý cư dân ở ghép mở ra:
   - Bấm **`+ Thêm người ở ghép`**:
     - **Họ và tên:** Tên người ở cùng (Ví dụ: `Trần Văn Bình`).
     - **CCCD/CMND:** Nhập số căn cước để phục vụ khai báo tạm trú.
     - **Số điện thoại:** Số liên lạc.
     - **Mối quan hệ:** Chọn gợi ý (*Bạn ở ghép, Vợ/Chồng, Con, Bố/Mẹ, Anh/Chị/Em, Đồng nghiệp*) hoặc tự gõ.
     - **Biển số xe:** Biển số xe của thành viên để quản lý vé xe hầm.
   - Bấm **`Lưu`**.
4. Bạn có thể thêm, sửa, xóa thành viên bất kỳ lúc nào khi có người mới chuyển vào hoặc dọn ra.

---

## 7. BƯỚC 6: QUY TRÌNH CHỐT TIỀN HÀNG THÁNG (ĐIỆN, NƯỚC & HÓA ĐƠN)

Tại menu **`⚡ Chốt điện nước & HĐ`**:

### 6.1. Chốt chỉ số điện nước
1. Chọn tab **`⚡ Chốt chỉ số điện nước`**.
2. Chọn **Kỳ chốt** (Ví dụ: `2026-11`).
3. Chọn căn hộ và bấm nút **`✏️ Ghi chỉ số phòng chọn`**:
   - Chỉ số cũ được hệ thống **tự động điền từ chỉ số mới của tháng trước**.
   - Bạn chỉ cần nhập chỉ số mới trên đồng hồ.
   - Phần mềm tính ngay sản lượng tiêu thụ ($kWh$ và $m^3$).
   - Bấm **`Lưu chỉ số`**. Căn hộ chuyển sang trạng thái **`Đã chốt`**.

### 6.2. Sinh hóa đơn hàng loạt
1. Chuyển sang tab **`💰 Hóa đơn & Thanh toán`**, chọn đúng kỳ tính tiền.
2. Bấm **`⚡ Tạo hóa đơn hàng loạt`**:
   - Hệ thống tự động tính chi phí điện, nước, phí dịch vụ (Wifi, rác, gửi xe) theo số người ở trong hợp đồng.
   - Toàn bộ hóa đơn được khởi tạo ở trạng thái **`Chưa thanh toán`**.

### 6.3. Thu tiền & Điều chỉnh phụ thu
- **Thu tiền:** Chọn hóa đơn $\rightarrow$ bấm **`💳 Thu tiền`** $\rightarrow$ bấm **`Đóng đủ`** (hoặc gõ số tiền đóng một phần) $\rightarrow$ bấm **`Xác nhận thanh toán`**.
- **Phụ thu / Giảm trừ:** Chọn hóa đơn $\rightarrow$ bấm **`✏️ Phụ thu`** $\rightarrow$ nhập số tiền phát sinh (số âm để giảm trừ, số dương để cộng thêm) $\rightarrow$ bấm **`Lưu thay đổi`**.

### 6.4. Xuất phiếu báo tiền phòng ra file PDF
1. Chọn hóa đơn của căn hộ cần in phiếu thu.
2. Bấm **`📄 Xuất PDF`** $\rightarrow$ chọn nơi lưu file.
3. Phiếu thu hiển thị đầy đủ thông tin: Tên căn hộ, Tòa nhà, Cư dân, Kỳ thanh toán, chi tiết chỉ số cũ/mới, từng mục tiền và chữ ký hai bên.

---

## 8. BƯỚC 7: NGHIỆP VỤ GIA HẠN & THANH LÝ TRẢ PHÒNG

Tại menu **`📄 Hợp đồng thuê`**:

### 7.1. Gia hạn hợp đồng
Khi hợp đồng gần hết hạn:
1. Chọn hợp đồng $\rightarrow$ bấm **`📅 Gia hạn`**.
2. Nhập **Ngày kết thúc mới** và **Giá thuê mới** (nếu có điều chỉnh).
3. Bấm **`Xác nhận gia hạn`**.

### 7.2. Thanh lý trả phòng & Quyết toán đối soát cọc/nợ
Khi cư dân kết thúc hợp đồng dọn đi:
1. Chọn hợp đồng $\rightarrow$ bấm **`📋 Thanh lý trả phòng`**.
2. Hộp thoại **Bảng đối soát & Quyết toán thanh lý** tự động tính toán:
   - Tiền đặt cọc đang giữ.
   - Tổng công nợ còn thiếu.
   - Số tiền hoàn lại thực tế (hoặc số tiền khách phải nộp thêm).
3. Bấm **`Xác nhận thanh lý & Trả phòng`**:
   - Hợp đồng chuyển sang **`Đã thanh lý`**.
   - Căn hộ tự động chuyển về trạng thái **`Trống`** (màu xanh lá) để đón khách mới.

---

## 9. BƯỚC 8: MÀN HÌNH DASHBOARD TỔNG QUAN & BÁO CÁO EXCEL

### 8.1. Dashboard chỉ số kinh doanh
Menu **`📊 Tổng quan`** cung cấp báo cáo tức thì:
- **🏠 Căn hộ & Tỷ lệ lấp đầy:** Số căn đang thuê / tổng số căn và tỷ lệ lấp đầy (%).
- **💰 Doanh thu tháng này:** Tổng số tiền thực tế đã thu.
- **⚠️ Tổng công nợ:** Toàn bộ số tiền cư dân còn nợ.
- **📋 Hợp đồng sắp hết hạn:** Cảnh báo hợp đồng hết hạn trong 30 ngày.
- **Bảng cảnh báo chưa chốt điện nước:** Danh sách căn hộ chưa ghi chỉ số.
- **Bảng danh sách hóa đơn còn nợ:** Chi tiết số tiền còn nợ theo từng căn hộ.

### 8.2. Xuất báo cáo doanh thu tài chính Excel (.xlsx)
1. Vào **`⚙️ Báo cáo & Cài đặt`** $\rightarrow$ tab **`📊 Doanh thu năm & Báo cáo Excel`**.
2. Chọn năm cần xuất (Ví dụ: `2026`).
3. Bấm nút **`📊 Xuất báo cáo Excel (.xlsx)`** $\rightarrow$ chọn nơi lưu file.
4. Bảng tính Excel thống kê doanh thu 12 tháng, đóng khung kẻ bảng đẹp mắt, chuẩn font tiếng Việt và định dạng tiền tệ chuyên nghiệp.

---

## 10. BƯỚC 9: NHẬP DỮ LIỆU HÀNG LOẠT TỪ FILE EXCEL (.XLSX / .XLS)

Để tiết kiệm thời gian khi bạn đã có sẵn dữ liệu trên bảng tính Excel, phần mềm hỗ trợ tính năng **`📥 Nhập Excel`** thông minh tại **tất cả 7 màn hình CRUD nghiệp vụ**:
1. **🏢 Quản lý Tòa nhà (`BuildingPanel`)**
2. **🏠 Quản lý Căn hộ / Phòng (`RoomPanel`)**
3. **👤 Quản lý Cư dân (`TenantPanel`)**
4. **🛋 Quản lý Trang thiết bị nội thất (`RoomAssetDialog`)**
5. **👥 Quản lý Người ở ghép (`RoomOccupantDialog`)**
6. **📄 Quản lý Hợp đồng thuê (`ContractPanel`)**
7. **⚡ Chốt chỉ số Điện / Nước (`BillingPanel` Tab 1)**

### 10.1. Quy trình nhập dữ liệu chuẩn 3 bước:
1. **Bước 1 — Tải file mẫu:**
   - Tại bất kỳ màn hình nào trong 7 màn hình trên, bấm nút **`📥 Nhập Excel`**.
   - Bấm nút **`📄 Tải file mẫu Excel (.xlsx)`** ở góc trên bên phải hộp thoại để lưu file mẫu chuẩn về máy tính.
   - File mẫu có sẵn tiêu đề cột bằng tiếng Việt và các dòng dữ liệu ví dụ thực tế.

2. **Bước 2 — Điền dữ liệu & Chọn file:**
   - Điền dữ liệu của bạn vào file Excel vừa tải (hoặc định dạng file sẵn có theo các cột mẫu).
   - Phần mềm **tự động xử lý thông minh**:
     - *CCCD và Số điện thoại:* Tự động bảo toàn số 0 ở đầu nếu Excel bị mất số 0 (ví dụ `901234567` tự động hiểu là `0901234567`).
     - *Ngày tháng:* Tự động nhận diện nhiều định dạng (`dd/MM/yyyy`, `yyyy-MM-dd`, ngày Excel...).
     - *Tòa nhà trong danh sách căn hộ:* Nếu tên tòa nhà chưa tồn tại trong hệ thống, phần mềm sẽ **tự động khởi tạo tòa nhà mới**!
     - *Hợp đồng thuê:* Tự động liên kết mã căn hộ với cư dân qua CCCD và chuyển trạng thái phòng sang Đang thuê.
     - *Chỉ số điện nước:* Tự động kiểm tra số mới >= số cũ và tính toán điện năng, khối nước tiêu thụ.
   - Bấm nút **`📁 Chọn file Excel...`** để nạp file.

3. **Bước 3 — Xem trước & Xác nhận nạp vào CSDL:**
   - Bảng **Xem trước dữ liệu** hiển thị toàn bộ nội dung file kèm cột **Trạng thái**:
     - 🟩 **`✓ Hợp lệ`:** Dòng dữ liệu chuẩn, sẵn sàng nhập.
     - 🟥 **`✕ [Chi tiết lỗi]`:** Báo rõ lý do (trùng mã phòng, thiếu tên, CCCD sai số lượng ký tự, giá tiền âm...).
   - Bấm nút **`Xác nhận nhập (X dòng hợp lệ)`** để đưa dữ liệu vào hệ thống.
   - Phần mềm sẽ hiển thị báo cáo tổng kết chi tiết số bản ghi thành công và bỏ qua các bản ghi lỗi/trùng.

---

## 11. BƯỚC 10: ĐỔI GIAO DIỆN SÁNG/TỐI & SAO LƯU/KHÔI PHỤC CSDL

### 11.1. Đổi giao diện Sáng / Tối
Bấm nút **`🌓 Giao diện Sáng / Tối`** ở chân thanh menu Sidebar để đổi ngay giữa giao diện Sáng (FlatLaf Light) và giao diện Tối (FlatLaf Dark).

### 11.2. Sao lưu CSDL an toàn (Khuyên dùng hàng tuần)
1. Vào **`⚙️ Báo cáo & Cài đặt`** $\rightarrow$ tab **`⚙️ Đơn giá & Hệ thống`**.
2. Bấm nút **`💾 Sao lưu CSDL ra file (.db)`**.
3. Chọn thư mục an toàn (USB hoặc ổ đám mây). File tạo ra có dạng `boarding_house_backup_YYYYMMDD_HHMMSS.db`.

### 11.3. Khôi phục CSDL
Khi cài đặt máy mới: Vào tab **`⚙️ Đơn giá & Hệ thống`** $\rightarrow$ bấm **`📥 Khôi phục CSDL từ file backup (.db)`** $\rightarrow$ chọn file `.db` đã lưu.

---

> 💡 **Ghi chú dữ liệu:** Phần mềm chạy hoàn toàn **Offline**, bảo mật 100% dữ liệu của chủ nhà tại thư mục `data/boarding_house.db`.
