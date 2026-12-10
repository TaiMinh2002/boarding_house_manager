# Kế hoạch nâng cấp dự án mô phỏng quản lý nhà trọ

## Mục tiêu và phạm vi

Hoàn thiện mã nguồn để người mua có thể chạy, kiểm thử và trình diễn trọn quy trình: tạo hợp đồng → nhập chỉ số điện nước → lập hóa đơn → ghi nhận thu tiền → xem công nợ → thanh lý hợp đồng. Mọi khoản thu, cấn trừ và hoàn cọc chỉ là **dữ liệu mô phỏng được ghi trong ứng dụng**. Ứng dụng không kết nối ngân hàng, ví điện tử, cổng thanh toán hoặc xác nhận giao dịch thực.

Ưu tiên tính đúng và nhất quán của nghiệp vụ trước khi thêm màn hình mới. Dùng dữ liệu mẫu hư cấu, không đưa thông tin người thuê thật vào bản phân phối.

## Thứ tự triển khai

| Giai đoạn | Ước lượng | Kết quả bàn giao |
| --- | --- | --- |
| 1. Cô lập dữ liệu kiểm thử | 1–2 ngày | `mvn test` chạy trên database riêng, không đụng dữ liệu ứng dụng. |
| 2. Sửa lập hóa đơn | 2–3 ngày | Hóa đơn đúng kỳ thuê, đủ dữ liệu tính phí. |
| 3. Ghi nhận thu tiền mô phỏng | 1–2 ngày | Xem được lịch sử từng lần ghi nhận. |
| 4. Thanh lý và bảo vệ dữ liệu | 2–3 ngày | Cọc, công nợ và hóa đơn nhất quán sau thanh lý. |
| 5. Hoàn thiện bản demo | 1–2 ngày | Dữ liệu mẫu, nhãn mô phỏng, sao lưu và tài liệu sử dụng. |

Tổng ước lượng: **7–12 ngày làm việc cho một người**, phụ thuộc vào quyết định về cách tính tiền khi thuê giữa tháng và phạm vi giao diện cần chỉnh.

## 1. Cô lập dữ liệu kiểm thử

- Cho `DatabaseManager` nhận đường dẫn database qua cấu hình; mặc định vẫn dùng `data/boarding_house.db`, còn test dùng file tạm riêng.
- Chuyển các test hiện gọi `clearAllData()` và `seedDemoData()` sang database tạm. Không chạy các test hiện tại trên dữ liệu đang dùng trước khi hoàn tất bước này.
- Khai báo phiên bản Maven Surefire tương thích JUnit 5 trong `pom.xml` để `mvn test` là lệnh kiểm thử chuẩn.
- Kiểm tra test độc lập về dữ liệu và có thể chạy lại nhiều lần.

**Hoàn thành khi:** `mvn test` không tạo, xóa hoặc sửa dữ liệu ở `data/boarding_house.db`; các test nghiệp vụ chạy được trên database riêng.

## 2. Sửa lập hóa đơn

- Trong `BillingService`, chỉ chọn hợp đồng có thời gian thuê giao với kỳ cần lập hóa đơn; kiểm tra định dạng kỳ `yyyy-MM`.
- Khi tính điện hoặc nước theo đồng hồ, yêu cầu chỉ số của kỳ đó trước khi lập hóa đơn. Thông báo rõ phòng nào còn thiếu để người dùng bổ sung.
- Không cho sửa chỉ số đã liên kết với hóa đơn. Nếu hóa đơn chưa ghi nhận thu tiền, cho phép xóa hóa đơn rồi lập lại sau khi sửa chỉ số.
- Chốt quy tắc thuê giữa tháng trước khi code: đề xuất **tiền phòng tính theo số ngày thuê trong tháng**, điện nước theo chỉ số, còn phí cố định tính một lần cho kỳ có thuê. Ghi quy tắc này trong giao diện/tài liệu và kiểm thử tháng 28, 29, 30, 31 ngày.
- Giữ ràng buộc một hóa đơn cho mỗi hợp đồng và kỳ; không tạo trùng khi chạy lại.

**Hoàn thành khi:** không lập hóa đơn ngoài thời gian thuê; không có hóa đơn mặc nhiên tính điện/nước bằng 0 do thiếu chỉ số; kết quả tính tiền có test cho tháng đủ và tháng thuê một phần.

## 3. Ghi nhận thu tiền mô phỏng

- Thêm bảng lưu từng lần ghi nhận: hóa đơn, số tiền, ngày, ghi chú và thời điểm tạo. Đây là lịch sử thao tác nội bộ, không phải chứng từ ngân hàng.
- Cập nhật `PaymentDialog`, `BillingService` và DAO để lưu cả số tiền lẫn ô “Ghi chú thu tiền” đang có trên giao diện.
- Tính `paid_amount`, trạng thái `UNPAID`/`PARTIAL`/`PAID` từ lịch sử ghi nhận trong cùng một giao dịch database; chặn số tiền âm, bằng 0 hoặc vượt số còn nợ.
- Thêm cách xem lịch sử ghi nhận của một hóa đơn. Đổi nhãn thao tác thành “Ghi nhận thu tiền (mô phỏng)”.
- Với dữ liệu hóa đơn cũ đã có `paid_amount`, tạo bản ghi lịch sử ban đầu khi nâng cấp database để tổng lịch sử khớp số đã lưu.

**Hoàn thành khi:** có thể ghi nhận hai lần thu cho một hóa đơn, xem lại cả hai và thấy tổng đã thu/còn nợ/trạng thái khớp nhau sau khi mở lại ứng dụng.

## 4. Thanh lý và bảo vệ dữ liệu

- Lưu một bản quyết toán mô phỏng cho hợp đồng: cọc ban đầu, nợ tại thời điểm thanh lý, số cọc cấn nợ, số hoàn cọc hoặc số còn phải thu, ngày và ghi chú.
- Nếu cấn cọc vào công nợ, phân bổ khoản cấn trừ vào hóa đơn còn nợ và lưu nguồn là “cấn cọc”; cập nhật công nợ trong cùng giao dịch với việc kết thúc hợp đồng và trả phòng.
- Chặn thay đổi phụ thu khiến tổng hóa đơn thấp hơn số đã ghi nhận. Chỉ cho xóa hóa đơn chưa có lần ghi nhận; các trường hợp đã thu cần thao tác điều chỉnh có lưu dấu vết.
- Kiểm tra các trường hợp cọc lớn hơn, bằng và nhỏ hơn nợ. Số tiền âm ở kết quả quyết toán biểu thị khoản còn phải thu, không biểu thị một giao dịch thực.

**Hoàn thành khi:** màn hình quyết toán, công nợ hóa đơn và trạng thái phòng/hợp đồng cùng phản ánh một kết quả; không thể xóa mất lịch sử thu tiền.

## 5. Hoàn thiện bản demo

- Chuẩn bị dữ liệu mẫu hư cấu gồm: phòng trống, phòng đang thuê, hợp đồng sắp hết hạn, hóa đơn chưa thu/thu một phần/đã thu và một tình huống thanh lý.
- Đánh dấu “Dữ liệu mô phỏng” trên màn hình giới thiệu và các PDF liên quan; dùng từ “ghi nhận thu tiền” nhất quán ở giao diện và tài liệu.
- Kiểm tra `BackupService` với SQLite WAL; tạo bản sao nhất quán, kiểm tra file trước khi khôi phục và lưu bản dự phòng trước khi ghi đè.
- Cập nhật `HUONG_DAN_SU_DUNG.md` với kịch bản demo từng bước và cách khôi phục dữ liệu mẫu an toàn. Ghi rõ yêu cầu JDK 17, Maven và môi trường có giao diện đồ họa.
- Chạy thử thủ công toàn bộ quy trình demo; mở lại ứng dụng để xác nhận dữ liệu được lưu.

**Hoàn thành khi:** người mua có thể chạy ứng dụng, thực hiện kịch bản demo từ đầu đến cuối, xuất PDF/Excel mẫu và khôi phục dữ liệu mẫu.

## Kiểm thử và điều kiện bàn giao

- Sau mỗi giai đoạn, thêm test cho quy tắc nghiệp vụ mới; cuối cùng chạy `mvn test` trên database tạm và kiểm tra thủ công các màn hình Swing liên quan.
- Kiểm tra nhập Excel, báo cáo doanh thu, PDF và sao lưu/khôi phục sau thay đổi cấu trúc dữ liệu.
- Không dùng database chứa thông tin thật để kiểm thử hoặc quay video demo.
- Bản bàn giao gồm mã nguồn, dữ liệu mẫu hư cấu, hướng dẫn chạy, hướng dẫn demo và danh sách giới hạn của bản mô phỏng.

## Ngoài phạm vi đợt nâng cấp này

Thanh toán trực tuyến, QR chuyển tiền thật, webhook ngân hàng, đối soát giao dịch thật, phân quyền nhiều nhân viên và đồng bộ nhiều máy. Chỉ xem xét các tính năng này trong một phiên bản khác nếu mục tiêu sản phẩm thay đổi.
