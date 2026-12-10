# Hướng dẫn sử dụng BHM Manager

Ứng dụng quản lý tòa nhà, căn hộ, cư dân, hợp đồng thuê, chỉ số điện nước và hóa đơn. Các thao tác **ghi nhận thu tiền, cấn cọc và hoàn cọc chỉ lưu dữ liệu mô phỏng trong ứng dụng**. Phần mềm không kết nối ngân hàng hoặc cổng thanh toán.

## Mục lục

1. [Chuẩn bị và khởi động](#1-chuẩn-bị-và-khởi-động)
2. [Cách làm việc trên giao diện](#2-cách-làm-việc-trên-giao-diện)
3. [Thiết lập đơn giá](#3-thiết-lập-đơn-giá)
4. [Tạo tòa nhà và căn hộ](#4-tạo-tòa-nhà-và-căn-hộ)
5. [Quản lý cư dân và hợp đồng](#5-quản-lý-cư-dân-và-hợp-đồng)
6. [Chốt điện nước và lập hóa đơn](#6-chốt-điện-nước-và-lập-hóa-đơn)
7. [Ghi nhận thu tiền, phụ thu và thanh lý](#7-ghi-nhận-thu-tiền-phụ-thu-và-thanh-lý)
8. [Tổng quan và báo cáo](#8-tổng-quan-và-báo-cáo)
9. [Nhập Excel hàng loạt](#9-nhập-excel-hàng-loạt)
10. [Sao lưu, khôi phục và chạy demo](#10-sao-lưu-khôi-phục-và-chạy-demo)
11. [Xử lý lỗi thường gặp](#11-xử-lý-lỗi-thường-gặp)

## 1. Chuẩn bị và khởi động

### 1.1. Yêu cầu

- JDK 17 trở lên và Maven đã cài đặt.
- Máy có giao diện đồ họa. Ứng dụng Swing không chạy trên terminal không có màn hình.
- Mở terminal tại thư mục gốc của dự án.

Chạy ứng dụng:

```bash
mvn compile exec:java
```

Ứng dụng mặc định dùng `data/boarding_house.db`. Khi chạy lần đầu, phần mềm tạo database và các bảng cần thiết. Để chạy với một database riêng, dùng:

```bash
mvn compile exec:java -Dbhm.db.path=target/my-demo.db
```

Đường dẫn sau `-Dbhm.db.path=` là nơi lưu dữ liệu. Hãy dùng một file riêng khi thử tính năng hoặc nhập bộ dữ liệu mẫu. Đóng ứng dụng trước khi chuyển sang một database khác.

### 1.2. Dữ liệu và kiểm thử

- Dữ liệu của ứng dụng được giữ sau khi đóng cửa sổ. Việc tạo lại file `.jar` không xóa database.
- `mvn test` dùng database thử nghiệm trong `target/test-data/`. Không sao chép database đang làm việc vào đó vì các bài kiểm thử sẽ xóa và nạp lại dữ liệu.
- Trước khi nhập dữ liệu thật hoặc thử khôi phục, hãy tạo bản sao lưu theo [mục 10](#10-sao-lưu-khôi-phục-và-chạy-demo).

## 2. Cách làm việc trên giao diện

Thanh bên trái gồm **Tổng quan**, **Quản lý Tòa nhà**, **Quản lý Căn hộ**, **Quản lý Cư dân**, **Hợp đồng thuê**, **Chốt điện nước & HĐ** và **Báo cáo & Cài đặt**. Chọn một mục để mở màn hình tương ứng.

Trên các bảng danh sách, chọn một dòng trước khi bấm **Sửa**, **Xóa**, **Trang thiết bị**, **Người ở ghép**, **Gia hạn** hoặc **Thanh lý trả phòng**. Nút **Làm mới** tải lại dữ liệu. Một số bảng có bộ lọc trạng thái, kỳ hoặc ô tìm kiếm; bộ lọc chỉ thay đổi danh sách đang xem, không xóa dữ liệu.

Quy trình vận hành thường là:

1. Thiết lập đơn giá dịch vụ.
2. Tạo tòa nhà, căn hộ và cư dân.
3. Lập hợp đồng cho căn hộ trống.
4. Chốt chỉ số điện nước của kỳ.
5. Tạo hóa đơn, ghi nhận khoản đã thu và theo dõi công nợ.
6. Gia hạn hoặc thanh lý hợp đồng khi cần.

## 3. Thiết lập đơn giá

Mở **Báo cáo & Cài đặt → Đơn giá & Hệ thống**. Nhập đơn giá điện theo kWh; chọn cách tính nước **theo đồng hồ** hoặc **theo số người**; nhập đơn giá nước, phí Wifi, rác và gửi xe. Bấm **Lưu cài đặt đơn giá**.

Giá trị đang hiển thị là mức dùng để lập hóa đơn mới. Kiểm tra lại trước khi tạo hóa đơn hàng loạt. Khi chọn tính nước theo người, vẫn cần có bản ghi chỉ số điện nước của kỳ để hoàn tất bước chốt kỳ. Các khoản phí theo người dùng số người ghi trong hợp đồng.

## 4. Tạo tòa nhà và căn hộ

### 4.1. Tòa nhà

Mở **Quản lý Tòa nhà → + Thêm tòa nhà**. Nhập tên duy nhất, địa chỉ, số tầng và mô tả. Có thể bật phần tự động tạo căn hộ rồi nhập số căn mỗi tầng, tiền tố mã căn, loại căn, diện tích và giá thuê. Kiểm tra số căn và mã được hiển thị trước khi bấm **Lưu**.

Với tòa nhà đã có, chọn dòng tòa nhà rồi bấm **Khởi tạo căn hộ** để tạo các căn theo tầng. Hãy kiểm tra mã để tránh trùng căn đã tạo. Nút **Sửa** cập nhật thông tin tòa nhà. Chỉ xóa được tòa nhà không còn căn hộ trực thuộc.

### 4.2. Căn hộ

Mở **Quản lý Căn hộ → + Thêm căn hộ**. Chọn tòa nhà; nhập mã căn duy nhất, loại căn, tầng, diện tích, giá thuê, số người tối đa và ghi chú. Trạng thái **Trống** nghĩa là có thể lập hợp đồng; **Đang thuê** nghĩa là đã có người thuê; **Bảo trì** nghĩa là tạm chưa cho thuê.

Lọc theo tòa, tầng hoặc trạng thái để tìm căn. Có thể đổi giữa **Lưới thẻ** và **Danh sách bảng**. Chọn căn rồi bấm **Trang thiết bị** để thêm, sửa hoặc xóa danh sách đồ bàn giao. Mỗi dòng thiết bị có tên, số lượng, tình trạng và ghi chú.

## 5. Quản lý cư dân và hợp đồng

### 5.1. Cư dân

Mở **Quản lý Cư dân → + Thêm cư dân**. Nhập họ tên và CCCD/CMND gồm **9 hoặc 12 chữ số**; các trường điện thoại, ngày sinh, quê quán và biển số xe giúp tra cứu. Ngày sinh nhập theo `dd/MM/yyyy`, ví dụ `15/03/1995`. CCCD không được trùng với người đã có. Ô tìm kiếm nhận tên, số điện thoại, CCCD hoặc biển số xe.

### 5.2. Lập hợp đồng

Mở **Hợp đồng thuê → + Lập hợp đồng mới**. Chọn căn hộ **Trống** và cư dân đại diện. Có thể bấm **+ Mới** bên cạnh ô cư dân để thêm người ngay trong quá trình lập. Nhập ngày bắt đầu, ngày kết thúc theo `dd/MM/yyyy`, giá thuê thỏa thuận, tiền đặt cọc, số người ở và ghi chú. Ngày kết thúc phải sau ngày bắt đầu; giá thuê và số người phải lớn hơn 0. Bấm **Lập hợp đồng**; căn chuyển sang **Đang thuê**.

Giá trên hợp đồng là giá dùng tính tiền phòng; giá niêm yết của căn là mức tham khảo khi lập hợp đồng. Nếu một hợp đồng đã có hóa đơn, ứng dụng chặn xóa hợp đồng đó. Dùng nghiệp vụ thanh lý để kết thúc hợp đồng.

### 5.3. Người ở ghép và gia hạn

Chọn hợp đồng rồi bấm **Người ở ghép**. Trong hộp thoại, bấm **+ Thêm người ở ghép** và điền họ tên, CCCD, điện thoại, quan hệ, biển số xe. Danh sách này thuộc **hợp đồng đang chọn**, không phải danh sách chung của tòa nhà.

Để gia hạn, chọn hợp đồng đang hiệu lực, bấm **Gia hạn**, nhập ngày kết thúc mới và giá thuê mới rồi xác nhận. Ngày mới phải sau ngày kết thúc hiện tại.

## 6. Chốt điện nước và lập hóa đơn

### 6.1. Chốt chỉ số

Mở **Chốt điện nước & HĐ → Chốt chỉ số điện nước**. Chọn kỳ dạng `yyyy-MM`, ví dụ `2026-12`. Chọn dòng phòng đang thuê, bấm **Ghi chỉ số**. Hộp thoại hiện chỉ số cũ, cho nhập chỉ số điện mới, nước mới và ngày chốt. Chỉ số mới không được nhỏ hơn chỉ số cũ. Bấm **Lưu chỉ số**, sau đó kiểm tra cột **Tiêu thụ** và trạng thái **Đã chốt**.

Với kỳ đầu tiên, hãy đối chiếu chỉ số cũ với biên bản bàn giao đồng hồ. Với kỳ tiếp theo, ứng dụng gợi ý chỉ số cũ từ kỳ trước. Hãy kiểm tra lại trước khi lưu. Chỉ số đã dùng trong hóa đơn không được sửa trực tiếp.

### 6.2. Lập hóa đơn tháng

Chuyển sang tab **Hóa đơn & Thanh toán**, chọn đúng kỳ, bấm **Tạo hóa đơn hàng loạt** và đọc xác nhận. Ứng dụng chỉ tạo hóa đơn cho hợp đồng có thời gian thuê giao với tháng đã chọn. Nếu phòng nào thiếu bản ghi chỉ số của kỳ, ứng dụng liệt kê các phòng đó và không tạo một phần hóa đơn.

Hóa đơn gồm tiền phòng, điện, nước, dịch vụ và phụ thu. Tiền phòng được tính theo số ngày thuê trong tháng, tính cả ngày đầu và ngày cuối. Phí cố định chỉ tính một lần cho kỳ có thuê. Sau khi tạo, kiểm tra **Tổng cộng**, **Đã đóng**, **Còn nợ** và **Trạng thái** trong bảng. Chọn đúng kỳ rồi bấm **Làm mới** nếu chưa thấy hóa đơn.

Nếu cần sửa chỉ số đã lập hóa đơn, chỉ có thể xóa hóa đơn khi hóa đơn chưa có lịch sử thu tiền hoặc điều chỉnh, sau đó sửa chỉ số và lập lại. Không dùng cách này cho hóa đơn đã ghi nhận thu tiền.

## 7. Ghi nhận thu tiền, phụ thu và thanh lý

### 7.1. Ghi nhận thu tiền mô phỏng

Chọn hóa đơn rồi bấm **Ghi nhận thu tiền (mô phỏng)**. Hộp thoại hiển thị tổng tiền, đã đóng và còn nợ. Nhập **Số tiền đóng lần này**; nút **Đóng đủ** điền toàn bộ số còn nợ. Nhập ghi chú nếu cần, rồi bấm **Ghi nhận thu tiền (mô phỏng)**. Có thể ghi nhận nhiều lần cho một hóa đơn. Nhấp chuột phải vào hóa đơn và chọn **Lịch sử ghi nhận** để xem từng khoản.

Đây là thao tác ghi sổ nội bộ, không nhận hoặc xác minh chuyển khoản. Đối chiếu tiền thực nhận bằng quy trình riêng trước khi nhập số tiền vào ứng dụng.

### 7.2. Phụ thu và PDF

Chọn hóa đơn rồi bấm **Phụ thu** để nhập khoản tăng hoặc giảm và lý do. Tổng hóa đơn sau điều chỉnh không được nhỏ hơn số đã ghi nhận thu. Lịch sử điều chỉnh được lưu để tra cứu. Hóa đơn có lịch sử thu tiền hoặc điều chỉnh không thể xóa.

Chọn hóa đơn và bấm **Xuất PDF** để lưu phiếu báo tiền phòng. Kiểm tra đúng phòng, kỳ, chỉ số, các khoản tiền và nhãn **Dữ liệu mô phỏng** trên file xuất.

### 7.3. Thanh lý trả phòng

Mở **Hợp đồng thuê**, chọn hợp đồng rồi bấm **Thanh lý trả phòng**. Hộp thoại đối soát cho biết tiền cọc, tổng nợ hóa đơn, phần cọc cấn vào nợ và số tiền dự kiến hoàn lại. Nếu nợ lớn hơn cọc, kết quả âm là khoản còn phải thu thêm.

Nhập ghi chú quyết toán và kiểm tra các số trước khi bấm **Xác nhận thanh lý & Trả phòng**. Khi xác nhận, ứng dụng lưu quyết toán, ghi phần cấn cọc vào lịch sử từng hóa đơn, chuyển hợp đồng sang **Đã thanh lý** và phòng về **Trống**. Chọn lại hợp đồng đã thanh lý để xem quyết toán đã lưu. Mọi khoản hoàn cọc hay thu thêm trên màn hình vẫn là dữ liệu mô phỏng.

## 8. Tổng quan và báo cáo

**Tổng quan** hiển thị số căn đang thuê trên tổng số căn, doanh thu thực thu tháng này, tổng công nợ, số hợp đồng sắp hết hạn, các căn chưa chốt điện nước và danh sách hóa đơn còn nợ. Bấm **Làm mới** sau khi nhập liệu ở màn hình khác.

Để xuất báo cáo, mở **Báo cáo & Cài đặt → Doanh thu năm & Báo cáo Excel**. Chọn năm, bấm **Xem** để cập nhật bảng. Bấm **Xuất báo cáo Excel (.xlsx)** và chọn nơi lưu. Kiểm tra năm và số liệu trên màn hình trước khi dùng báo cáo.

## 9. Nhập Excel hàng loạt

### 9.1. Bộ mẫu có sẵn

Thư mục `mau_excel_import/` chứa **7 file** với **155 dòng dữ liệu mô phỏng**. Mỗi file có dòng đầu là tiêu đề cột; các dòng sau là dữ liệu. Bộ mẫu dùng mã căn, tên tòa và CCCD nhất quán giữa các file. Các số CCCD và điện thoại chỉ là ví dụ hư cấu.

| File | Số dòng | Dùng tại | Điều cần biết |
| --- | ---: | --- | --- |
| `01_DanhSach_ToaNha.xlsx` | 5 | Quản lý Tòa nhà | Nhập trước để căn hộ liên kết đúng tòa. |
| `02_DanhSach_CanHo.xlsx` | 40 | Quản lý Căn hộ | Có 35 căn trống và 5 căn bảo trì. |
| `03_DanhSach_CuDan.xlsx` | 24 | Quản lý Cư dân | CCCD, điện thoại được lưu dạng văn bản để giữ số 0 đầu. |
| `04_DanhSach_HopDong.xlsx` | 20 | Hợp đồng thuê | Dùng 20 căn trống và 20 CCCD của file cư dân. |
| `05_DanhSach_TrangThietBi.xlsx` | 18 | Trang thiết bị của một căn | Cả file được nhập cho căn đang chọn; có thể chọn bớt dòng. |
| `06_DanhSach_NguoiOGhep.xlsx` | 8 | Người ở ghép của một hợp đồng | Chỉ giữ số dòng phù hợp hợp đồng đang chọn. |
| `07_DanhSach_ChiSoDienNuoc.xlsx` | 40 | Chốt chỉ số điện nước | Có kỳ `2026-11` và `2026-12` cho 20 căn có hợp đồng. |

**Dùng bộ mẫu trên database trống riêng.** Database tạo bằng `DemoDataLoader` ở [mục 10.3](#103-chạy-bản-demo-dữ-liệu-có-sẵn) đã có tòa, căn, cư dân và hợp đồng khác; nhập lại bộ mẫu vào đó sẽ gặp dòng trùng. Bộ mẫu Excel và database demo là hai cách khởi tạo độc lập.

### 9.2. Thứ tự và thao tác nhập

1. Trên database trống, nhập lần lượt file **01 → 02 → 03 → 04 → 07**. Không lập hợp đồng trước khi căn và cư dân đã có. File 05 và 06 nhập tại căn hoặc hợp đồng cụ thể khi cần.
2. Tại đúng màn hình, bấm **Nhập Excel → Chọn file Excel...** và chọn file `.xlsx` hoặc `.xls`. Nút **Tải file mẫu Excel (.xlsx)** trong hộp thoại tạo một mẫu trống/ít ví dụ theo đúng cột; bộ dữ liệu nhiều dòng nằm trong `mau_excel_import/`.
3. Xem bảng trước khi nhập. Dòng **Hợp lệ** được phép nhập; dòng có dấu lỗi nêu nguyên nhân. Bấm **Xác nhận nhập** để ghi các dòng hợp lệ. Đọc số thành công và số bị bỏ qua trong kết quả.
4. Bấm **Làm mới** tại màn hình tương ứng, kiểm tra tổng số dòng và thử tìm một mã cuối danh sách, ví dụ căn `E402` hoặc cư dân `000000001024`.

Không nhập cùng file hai lần vào một database khi chưa kiểm tra trùng. Dữ liệu đã nhập không tự hoàn tác bằng nút Hủy của hộp thoại. Hãy sao lưu trước khi nhập bộ dữ liệu thật.

### 9.3. Cách điền từng file

- **01 Tòa nhà:** Tên tòa là bắt buộc và phải duy nhất. Địa chỉ, số tầng dương và mô tả đi cùng tòa. Nếu muốn tự động khởi tạo căn hộ trong giao diện, không nhập thêm file 02 cho cùng các mã.
- **02 Căn hộ:** Mã căn duy nhất, tên tòa đúng như file 01, loại căn (`Studio`, `1 Phòng ngủ`, `2 Phòng ngủ`, `Duplex`, `Penthouse`), tầng dương, diện tích, giá thuê dương, sức chứa, trạng thái (`Trống` hoặc `Bảo trì`) và ghi chú. Nếu tên tòa chưa tồn tại, ứng dụng có thể tự tạo tòa với thông tin tối thiểu; nhập file 01 trước để giữ đủ địa chỉ và số tầng.
- **03 Cư dân:** Họ tên, CCCD 9 hoặc 12 số, điện thoại, ngày sinh `dd/MM/yyyy`, quê quán, biển số. Trong Excel, đặt cột CCCD và điện thoại ở dạng **Text/Văn bản** để giữ số 0 ở đầu.
- **04 Hợp đồng:** Mã căn phải tồn tại và đang **Trống**; CCCD phải có trong file 03. Nhập ngày bắt đầu và kết thúc `dd/MM/yyyy`, giá thuê dương, cọc không âm, số người dương, ghi chú. Mỗi dòng hợp đồng thành công chuyển căn tương ứng sang **Đang thuê**.
- **05 Trang thiết bị:** Tên, số lượng dương, tình trạng (`Tốt`, `Khá`, `Cần sửa`, `Hỏng`), ghi chú. File không có cột mã căn vì được nhập cho **căn đang mở hộp thoại Trang thiết bị**.
- **06 Người ở ghép:** Họ tên, CCCD, điện thoại, quan hệ, biển số. File không có cột mã hợp đồng vì được nhập cho **hợp đồng đang mở hộp thoại Người ở ghép**. Tám dòng là ngân hàng ví dụ; giữ lại số người phù hợp với hợp đồng và sức chứa căn trước khi nhập.
- **07 Chỉ số:** Mã căn đã tồn tại, kỳ `yyyy-MM`, điện cũ/mới, nước cũ/mới và ngày chốt `dd/MM/yyyy`. Số mới phải lớn hơn hoặc bằng số cũ. Các dòng mẫu được xếp theo từng căn: tháng 12 lấy số cuối tháng 11 làm số đầu tháng 12. Kiểm tra chỉ số trên đồng hồ trước khi dùng với dữ liệu thật.

Các cột có dấu `(*)` trong file là thông tin cần ưu tiên kiểm tra. Giữ nguyên **dòng tiêu đề, thứ tự cột và sheet đầu tiên** vì bộ nhập đọc dữ liệu theo vị trí cột. Không gộp ô trong vùng dữ liệu. Tiền nhập ở dạng số nguyên đồng; không cần gõ ký hiệu `đ` vào ô.

## 10. Sao lưu, khôi phục và chạy demo

### 10.1. Sao lưu

Mở **Báo cáo & Cài đặt → Đơn giá & Hệ thống → Sao lưu CSDL ra file (.db)**. Chọn nơi lưu và giữ file sao lưu ở vị trí dễ tìm. Ứng dụng tạo bản sao SQLite nhất quán kể cả khi có dữ liệu trong WAL. Kiểm tra tên file `boarding_house_backup_...db` và lưu bản sao ngoài thư mục dự án nếu đó là dữ liệu đang làm việc.

### 10.2. Khôi phục

Mở **Khôi phục CSDL từ file backup (.db)**, chọn file sao lưu và đọc xác nhận. Ứng dụng kiểm tra file trước khi khôi phục và lưu bản dự phòng `boarding_house_before_restore_...db` cạnh database hiện tại. Khôi phục sẽ thay dữ liệu hiện tại bằng dữ liệu trong bản sao; hãy kiểm tra đúng đường dẫn database và đúng file nguồn. Sau khi hoàn tất, xem lại Tổng quan, một hợp đồng và một hóa đơn để xác nhận dữ liệu mong muốn.

### 10.3. Chạy bản demo dữ liệu có sẵn

Từ thư mục gốc dự án, tạo database demo riêng:

```bash
mvn -q compile exec:java -Dexec.mainClass=com.bhm.DemoDataLoader
mvn -q compile exec:java -Dbhm.db.path=target/demo.db
```

Lệnh đầu tạo `target/demo.db` và từ chối ghi đè file đã tồn tại. Khi cần làm lại demo, **đóng ứng dụng**, đổi tên hoặc xóa riêng `target/demo.db`, `target/demo.db-wal` và `target/demo.db-shm`, rồi chạy lại lệnh đầu. Không thao tác trên `data/boarding_house.db` đang làm việc.

Trong demo: mở Tổng quan; xem kỳ hóa đơn `2026-10` có trạng thái thu khác nhau; thử ghi nhận thu tiền mô phỏng cho một hóa đơn còn nợ; xem lịch sử bằng menu chuột phải; thử tạo hóa đơn kỳ chưa có chỉ số để thấy thông báo thiếu; xem đối soát thanh lý một hợp đồng; xuất PDF, báo cáo Excel và tạo bản sao lưu. Chỉ bấm **Xác nhận thanh lý** khi bạn muốn thay đổi database demo.

## 11. Xử lý lỗi thường gặp

| Hiện tượng | Cách kiểm tra và xử lý |
| --- | --- |
| Không mở được cửa sổ | Kiểm tra JDK 17+, Maven và môi trường có màn hình đồ họa. Chạy lại từ thư mục dự án để xem thông báo lỗi. |
| Không thấy phòng khi lập hợp đồng | Phòng phải tồn tại và đang **Trống**. Kiểm tra bộ lọc hoặc trạng thái trong Quản lý Căn hộ. |
| Không tạo được hóa đơn | Chọn đúng kỳ `yyyy-MM`; kiểm tra hợp đồng có giao với kỳ và mỗi phòng đã chốt chỉ số kỳ đó. |
| Không sửa được chỉ số | Chỉ số đã liên kết hóa đơn. Kiểm tra hóa đơn và lịch sử thu tiền trước khi cân nhắc xóa, sửa, lập lại. |
| Dòng Excel báo trùng | Tìm mã căn, tên tòa hoặc CCCD trong ứng dụng; kiểm tra trùng trong cùng file. Không nhập lại file đã nhập thành công. |
| CCCD/điện thoại mất số 0 | Định dạng cột Excel thành **Text/Văn bản** rồi nhập lại giá trị. Không chỉ đổi định dạng sau khi Excel đã cắt số 0. |
| Hợp đồng từ Excel bị bỏ qua | Kiểm tra đã nhập tòa, căn, cư dân; mã căn đang **Trống**; CCCD khớp hoàn toàn; ngày kết thúc sau ngày bắt đầu. |
| Báo cáo hoặc Dashboard chưa cập nhật | Bấm **Làm mới** hoặc **Xem**, kiểm tra kỳ/năm và bộ lọc đang chọn. |
| Không tạo lại được `target/demo.db` | Đóng ứng dụng, đổi tên hoặc xóa file demo cũ cùng hai file `-wal`, `-shm`, rồi chạy lại `DemoDataLoader`. |

Khi cần báo lỗi, ghi lại màn hình, thao tác đã làm, kỳ hóa đơn và thông báo lỗi; không gửi database chứa thông tin cư dân thật nếu chưa được phép.
