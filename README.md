# GoNhanh

Ứng dụng Android luyện gõ nhanh tiếng Việt và tiếng Anh, chạy hoàn toàn offline.

**Tác giả:** Đàm Ngọc Sơn, MSSV K235480106061, lớp K59KTP.K01

## Ý tưởng
Gõ từng từ theo đoạn văn mẫu, xem ngay tốc độ và lỗi, rồi theo dõi tiến bộ qua lịch sử và kỷ lục.

## Chức năng chính
- 2 ngôn ngữ, 3 độ khó, 2 chế độ (hết đoạn văn, 60 giây).
- WPM, độ chính xác, số lỗi, thanh tiến độ cập nhật trực tiếp (tính theo từ đã chốt).
- Gõ Telex/VNI, chấp nhận cả `hòa` và `hoà`.
- Màn hình kết quả với danh sách từ gõ sai; lịch sử 20 lượt và biểu đồ WPM.
- Kỷ lục riêng cho từng tổ hợp lựa chọn; giao diện sáng/tối.

## Luật cần biết
- Đồng hồ chạy từ ký tự đầu tiên; dấu cách chốt từ.
- Từ cuối gõ đúng thì tự kết thúc; gõ sai thì nhấn dấu cách.
- Ở chế độ 60 giây, từ đang gõ dở khi hết giờ không được tính.

## Cách chạy
1. Mở thư mục dự án bằng Android Studio (File > Open) và chờ Gradle Sync (lần đầu cần Internet để tải thư viện).
2. Nếu báo lỗi JDK: Settings > Build Tools > Gradle > Gradle JDK, chọn JDK 17 hoặc 21.
3. Cắm điện thoại Android 8.0 trở lên (bật USB debugging) hoặc mở máy ảo, rồi nhấn Run.
4. Tạo APK: Build > Build APK(s) (hoặc Generate App Bundles or APKs). File nằm trong `app/build/outputs/apk/debug/`.

Unit test: nhấp chuột phải vào `ScoringTest` và chọn Run.

## Hạn chế
Một số bàn phím vẫn hiện gợi ý dù ứng dụng đã yêu cầu tắt. Việc chặn dán dựa trên độ dài văn bản thay đổi, nên chuỗi dán rất ngắn (1–2 ký tự) không bị phát hiện; tính năng gõ vuốt cũng bị chặn.
## Tài liệu

- [Prompt và yêu cầu chi tiết](prompt.md)
- [Nhật ký thực hiện và minh chứng](nhatky.md)