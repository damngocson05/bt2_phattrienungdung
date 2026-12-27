# GoNhanh — Ứng dụng luyện gõ nhanh trên Android

## Thông tin sinh viên

**Tác giả:** Đàm Ngọc Sơn, MSSV K235480106061, lớp K59KTP.K01

---

## 1. Giới thiệu ý tưởng

**GoNhanh** là ứng dụng Android gốc hỗ trợ luyện tập tốc độ và độ chính xác khi gõ phím trên điện thoại bằng cả **Tiếng Việt** và **English**. Ứng dụng được thiết kế theo hướng tối giản, dễ đọc, hoạt động **hoàn toàn ngoại tuyến (offline)**, không yêu cầu đăng nhập, không kết nối mạng và không xin quyền `INTERNET`.

Điểm chú trọng của ứng dụng là hỗ trợ tự nhiên bộ gõ tiếng Việt (**Telex / VNI**) trên bàn phím di động: không can thiệp vào vùng đang soạn (`composition`), chỉ chấm điểm khi từ được chốt bằng dấu cách, đồng thời chấp nhận cả hai quy tắc đặt dấu thanh ở cuối âm tiết mở (ví dụ: `hòa` / `hoà`, `thủy` / `thuỷ`).

---

## 2. Chức năng chính

### a) Trang chủ
- Chọn **Ngôn ngữ**: Tiếng Việt / English.
- Chọn **Độ khó**:
  - *Dễ*: 20–30 từ, không dấu câu.
  - *Vừa*: 35–50 từ, có dấu câu.
  - *Khó*: 50–70 từ, có số và ký hiệu phổ biến trên bàn phím điện thoại.
- Chọn **Chế độ luyện tập**:
  - *Hết đoạn văn*: hoàn thành toàn bộ đoạn mẫu (tự động kết thúc khi gõ đúng từ cuối; nếu từ cuối sai thì nhấn dấu cách để kết thúc).
  - *60 giây*: đếm ngược 60 giây, tự động nối thêm đoạn mới trước khi hết chữ; từ đang gõ dở khi hết giờ không tính vào kết quả.
- Hiển thị **kỷ lục WPM** tách riêng theo từng tổ hợp *Ngôn ngữ + Độ khó + Chế độ*.
- Điều hướng tới màn hình **Luyện gõ** hoặc **Lịch sử**.

### b) Luyện gõ
- **Đồng hồ** chỉ bắt đầu chạy từ ký tự đầu tiên được nhập.
- Cập nhật trực tiếp **WPM**, **độ chính xác (%)**, **số lỗi** và **thanh tiến độ**.
- Đoạn văn mẫu cỡ chữ lớn, tự động cuộn để luôn nhìn thấy từ đang gõ và ô nhập kể cả khi bàn phím mở; hỗ trợ giữ nguyên trạng thái lượt gõ khi xoay màn hình.
- Tô nền từ đang gõ; đánh dấu từ đã chốt: màu xanh nếu đúng, màu đỏ và gạch chân nếu sai (đã chốt không sửa lại).
- Chống dán văn bản (từ menu ngữ cảnh, phím tắt `Ctrl+V` hoặc gợi ý clipboard) nhưng vẫn đảm bảo tương thích với quá trình biến đổi ký tự của Telex/VNI; tắt tự động sửa lỗi và gợi ý từ.
- Các nút thao tác nhanh: **Làm lại**, **Đổi đoạn**, **Thoát**.

### c) Kết quả
- Hiển thị **WPM**, **Ký tự/phút (CPM)**, **Độ chính xác (%)**, **Tỉ lệ lỗi (%)** và **Thời gian**.
- Thông báo khi **phá kỷ lục mới**.
- Liệt kê **danh sách từ gõ sai** (gồm từ đúng và từ đã gõ).
- Nút **Gõ lại** và **Về trang chủ**.

### d) Lịch sử
- Lưu và hiển thị **20 lượt luyện tập gần nhất**.
- Vẽ **biểu đồ đường WPM** bằng Jetpack Compose `Canvas` (chiều từ cũ bên trái sang mới bên phải, xử lý cả trường hợp chỉ có 1 lượt).
- Nút **Xóa lịch sử** có hộp thoại xác nhận; thao tác xóa lịch sử không làm mất kỷ lục WPM.

---

## 3. Công nghệ sử dụng

- **Ngôn ngữ lập trình:** Kotlin
- **Giao diện:** Jetpack Compose, Material 3 (hỗ trợ giao diện Sáng / Tối, màu chủ đạo xanh dương), Canvas API
- **Kiến trúc:** MVVM (Model - View - ViewModel) kết hợp Repository và StateFlow
- **Điều hướng:** Jetpack Navigation Compose
- **Lưu trữ cục bộ:** Preferences DataStore (lưu lịch sử 20 lượt gần nhất và kỷ lục theo từng cấu hình)
- **Xử lý tiếng Việt:** `java.text.Normalizer` (chuẩn hóa Unicode NFC và đối chiếu dấu thanh mở rộng)
- **Kiểm thử đơn vị:** JUnit 4 (cho bộ chuẩn hóa dấu tiếng Việt `VietnameseNormalizer` và bộ tính điểm `TypingCalculator`)
- **Yêu cầu SDK:** `minSdk = 26` (Android 8.0), `compileSdk = 35`, `targetSdk = 35`

---

## 4. Cấu trúc mã nguồn chính

- `data/model/`: Định nghĩa các mô hình dữ liệu (`TypingModels.kt`).
- `data/source/`: Kho 30 đoạn văn mẫu tự biên soạn (`PassageRepository.kt`).
- `data/local/`: Lưu trữ DataStore (`TypingPreferencesDataStore.kt`).
- `data/repository/`: Điều phối dữ liệu luyện tập, lịch sử và kỷ lục (`TypingRepository.kt`).
- `domain/`: Logic chuẩn hóa dấu tiếng Việt (`VietnameseNormalizer.kt`) và tính điểm (`TypingCalculator.kt`).
- `ui/`: Các màn hình và ViewModel (`home`, `practice`, `result`, `history`, `navigation`, `theme`).
- `src/test/`: Bộ unit test cho chuẩn hóa dấu và tính điểm (`VietnameseNormalizerTest.kt`, `TypingCalculatorTest.kt`).

---

## 5. Hướng dẫn build và chạy

### Yêu cầu môi trường
- **Android Studio** phiên bản hỗ trợ AGP 8.7.x và Kotlin 2.0.x (ví dụ: Android Studio Ladybug trở lên).
- **JDK 17**.
- Thiết bị Android thật hoặc máy ảo (Emulator) chạy **Android 8.0 (API 26)** trở lên.

### Chạy ứng dụng bằng Android Studio
1. Mở Android Studio và chọn **Open**, trỏ tới thư mục gốc `GoNhanh`.
2. Đợi Android Studio đồng bộ Gradle (**Sync Project with Gradle Files**).
3. Chọn thiết bị đích (máy ảo hoặc điện thoại đã bật USB Debugging).
4. Nhấn **Run** (`Shift + F10`) để biên dịch và cài đặt ứng dụng.

### Build và chạy bằng dòng lệnh (Gradle Wrapper)
Di chuyển vào thư mục gốc dự án và chạy các lệnh sau:

- **Build file APK bản Debug:**
  ```bash
  ./gradlew assembleDebug
  ```
- **Cài đặt trực tiếp lên thiết bị đang kết nối:**
  ```bash
  ./gradlew installDebug
  ```
- **Chạy các Unit Test (JUnit):**
  ```bash
  ./gradlew testDebugUnitTest
  ```
  *(Trên Windows sử dụng `gradlew.bat` thay cho `./gradlew`.)*

## 6. Nguồn gốc và kiểm thử

Mã và bản nháp README được Google AI Studio sinh từ prompt trong [prompt.md](prompt.md); thông tin sinh viên được bổ sung từ README trước. Gradle wrapper được lấy từ repo và lỗi chuẩn hóa tiếng Việt trong VietnameseNormalizer được sửa thủ công sau kiểm thử. Chi tiết quá trình và hình ảnh: [nhatky.md](nhatky.md).

Đã chạy thử bài Tiếng Việt trên LDPlayer-1; 13 unit test đạt trong dự án riêng sau sửa. Các chế độ khác, Telex/VNI và thiết bị thật chưa được kiểm thử đầy đủ. Xem nhật ký để phân biệt ảnh bản cũ và bản AI Studio.