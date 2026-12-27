Hãy tạo một ứng dụng Android gốc tên "GoNhanh" để luyện gõ nhanh. Dùng Kotlin, Jetpack Compose, Material 3, kiến trúc MVVM, minSdk 26. Chạy hoàn toàn offline, không đăng nhập, không gọi API, không dùng Gemini hay Firebase, không xin quyền INTERNET. Dự án phải mở và biên dịch được bằng Android Studio.

## 1. Màn hình
a) Trang chủ: tên app; chọn ngôn ngữ (Tiếng Việt / English); chọn độ khó (Dễ / Vừa / Khó); chọn chế độ (Hết đoạn văn / 60 giây); nút "Bắt đầu"; nút "Lịch sử"; kỷ lục WPM theo đúng các lựa chọn hiện tại.
b) Luyện gõ: đồng hồ, WPM, độ chính xác, số lỗi (cập nhật trực tiếp); thanh tiến độ; đoạn văn mẫu; ô nhập; nút "Làm lại", "Đổi đoạn", "Thoát".
c) Kết quả: WPM, ký tự/phút, độ chính xác, tỉ lệ lỗi, thời gian, danh sách từ gõ sai (từ đúng và từ đã gõ), thông báo khi phá kỷ lục; nút "Gõ lại" và "Về trang chủ".
d) Lịch sử: 20 lượt gần nhất, biểu đồ đường WPM vẽ bằng Canvas (cũ bên trái, mới bên phải, vẫn đúng khi chỉ có 1 lượt), nút xóa lịch sử có hộp xác nhận. Xóa lịch sử không xóa kỷ lục.

## 2. Luật
- Đồng hồ chỉ chạy từ ký tự đầu tiên.
- Từ đang gõ được tô nền; từ đã xong: đúng màu xanh, sai màu đỏ và gạch chân.
- Nhấn dấu cách để chốt từ. Đã chốt thì không sửa lại.
- Chế độ "Hết đoạn văn": kết thúc khi từ cuối gõ đúng (không cần dấu cách). Nếu từ cuối gõ sai thì nhấn dấu cách để kết thúc.
- Chế độ 60 giây: kết thúc khi hết giờ, tự nối thêm đoạn mới trước khi hết chữ. Từ đang gõ dở khi hết giờ không tính.
- Không cho dán văn bản (kể cả từ gợi ý clipboard trên bàn phím), nhưng không được chặn nhầm khi Telex/VNI thay đổi vài ký tự.
- Tắt tự động sửa lỗi và gợi ý từ. Không dùng kiểu bàn phím mật khẩu vì sẽ làm hỏng Telex/VNI.

## 3. Cách tính
- So sánh từng ký tự theo vị trí của từ đã gõ với từ mẫu; ký tự thiếu hoặc thừa đều là lỗi.
- WPM = (số ký tự đúng / 5) / số phút. Ký tự/phút = số ký tự đúng / số phút.
- Độ chính xác = ký tự đúng / (ký tự đúng + ký tự lỗi) × 100%. Tỉ lệ lỗi = 100% − độ chính xác.
- Dấu cách sau một từ đúng tính là 1 ký tự đúng.
- Tránh chia cho 0.

## 4. Tiếng Việt
- Gõ được bằng Telex/VNI của bàn phím điện thoại. Dùng TextFieldValue và không can thiệp vào vùng đang soạn (composition).
- Chỉ chấm đúng/sai khi từ đã được chốt.
- Chuẩn hóa Unicode NFC trước khi so sánh; chấp nhận cả hai cách đặt dấu ở cuối âm tiết (hòa / hoà, thủy / thuỷ).

## 5. Dữ liệu
- Mỗi ngôn ngữ và mỗi độ khó có ít nhất 5 đoạn văn tự viết, lưu trong app.
- Dễ: 20–30 từ, không dấu câu. Vừa: 35–50 từ, có dấu câu. Khó: 50–70 từ, có số và ký hiệu. Chỉ dùng ký tự có sẵn trên bàn phím điện thoại.
- Lưu lịch sử và kỷ lục bằng DataStore. Kỷ lục tách riêng theo ngôn ngữ, độ khó, chế độ.

## 6. Giao diện
- Hiện đại, tối giản, màu chính xanh dương, hỗ trợ sáng/tối.
- Chữ đoạn mẫu to, dễ đọc; khi bàn phím mở vẫn thấy từ đang gõ và ô nhập (tự cuộn).
- Toàn bộ giao diện bằng tiếng Việt. Không mất dữ liệu lượt gõ khi xoay màn hình.

## 7. Kết quả cần tạo
- Toàn bộ mã nguồn.
- Unit test cho phần tính điểm và chuẩn hóa dấu.
- README.md tiếng Việt: tên app, ý tưởng, chức năng chính, cách chạy; tác giả: Đàm Ngọc Sơn, MSSV K235480106061, lớp K59KTP.K01.
