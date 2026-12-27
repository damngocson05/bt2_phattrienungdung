# Nhật ký thực hiện ứng dụng GoNhanh

Sinh viên: Đàm Ngọc Sơn, MSSV K235480106061, lớp K59KTP.K01.

## 1. Ý tưởng và yêu cầu

GoNhanh là ứng dụng luyện gõ tiếng Việt và tiếng Anh, hoạt động offline. Người dùng chọn ngôn ngữ, độ khó và chế độ; kết quả gồm tốc độ, độ chính xác và lịch sử. Yêu cầu chi tiết và prompt cuối được lưu tại [prompt.md](prompt.md).

Ảnh dưới đây là nội dung prompt mở lại trong dự án, không phải ảnh cuộc trao đổi ban đầu:

![Nội dung prompt](images/01-prompt.png)

![Nội dung prompt - phần 2](images/02-prompt.png)

![Nội dung prompt - phần 3](images/03-prompt.png)

Ảnh prompt trong cuộc hội thoại Claude ban đầu:

![Prompt goc - phan 1](images/01-hoithoai.png)

![Prompt goc - phan 2](images/02-hoithoai.png)

![Prompt goc - phan 3](images/03-hoithoai.png)

## 2. Sinh mã nguồn

Nhật ký ban đầu ghi mã nguồn hiện có được sinh bằng Claude. Ngày 27/12/2026, prompt trên (đã lược dòng thông tin tác giả) được gửi tới Google AI Studio để yêu cầu sinh mã; sau kiểm thử đã đưa bản AI Studio vào repo; bản Claude trước đó vẫn có trong lịch sử Git.

## 3. GitHub và lấy mã về

Ngày 27/12/2026 đã clone repo công khai https://github.com/damngocson05/bt2_phattrienungdung vào thư mục riêng. Lúc kiểm tra, nhánh main chỉ có README của commit khởi tạo; mã GoNhanh đang ở thư mục cục bộ riêng và chưa được đưa lên repo.

## 4. Biên dịch và chạy thử

Ngày 27/12/2026, mở GoNhanh trong Android Studio và chạy `.\gradlew.bat assembleDebug testDebugUnitTest --console=plain`: BUILD SUCCESSFUL, 41 tác vụ thực hiện. APK debug ở `app/build/outputs/apk/debug/app-debug.apk`.
![Kết quả build và kiểm thử](images/04-build-test.png)

Khi chạy thử, cần kiểm tra hai ngôn ngữ, các độ khó và chế độ, gõ Telex/VNI, dán văn bản, kết quả, lịch sử, kỷ lục và xoay màn hình. Ghi phiên bản Android, lỗi và cách sửa kèm ảnh chụp thật; không dùng ảnh giả cho các bước chưa thực hiện.

## 5. Chạy thử trên máy ảo LDPlayer-1

Ngày 27/12/2026, cài APK debug vào LDPlayer-1 và mở ứng dụng. Đã thử English, Dễ, 60 giây: nhập đúng và cố ý sai một từ; ứng dụng tô màu, cập nhật tốc độ và độ chính xác, hiện kết quả khi hết giờ và lưu vào lịch sử, kỷ lục. Chỉ số 3 WPM là kết quả thử chức năng có thời gian chờ, không phản ánh tốc độ gõ thực tế.

Chưa kiểm tra tiếng Việt, Telex/VNI, các độ khó và chế độ khác, xoay màn hình hoặc thiết bị thật.

![GoNhanh trên LDPlayer-1 - trang chủ](images/05-gonhanh-trang-chu.png)

![GoNhanh trên LDPlayer-1 - luyện gõ](images/06-gonhanh-luyen-go.png)

![GoNhanh trên LDPlayer-1 - kết quả kiểm thử](images/07-gonhanh-ket-qua.png)

## 6. Bổ sung minh chứng AI Studio và Git

Google AI Studio đã trả về mã Kotlin cho GoNhanh từ prompt đã lược thông tin tác giả. Bản sinh ra được trích xuất vào một dự án riêng để kiểm tra.

![Google AI Studio trả mã](images/08-aistudio-sinh-code.png)

![Git pull --ff-only](images/09-git-pull.png)

Các ảnh ở mục 5 ghi nhận bản GoNhanh trước đó, không phải bản trích xuất từ AI Studio. AI Studio cũng sinh README riêng; thông tin tác giả được bổ sung từ README hiện có.

## 7. Kiểm thử và hoàn thiện bản AI Studio

Mã Kotlin/Gradle được trích từ phản hồi Google AI Studio. Gradle wrapper lấy từ repo. Kiểm thử đơn vị ban đầu có 4 lỗi trong 13 bài vì chỉ số xử lý cụm NFD trong VietnameseNormalizer; đã sửa thủ công độ dài cụm từ 4 thành 3 và bỏ biến không dùng. Sau sửa, dự án riêng build assembleDebug và testDebugUnitTest thành công, 13 bài kiểm thử đạt.

Cài APK bản AI Studio lên LDPlayer-1, thử Tiếng Việt, Đễ, Hết đoạn văn: có nhập một từ sai có chủ ý, hoàn thành bài và thấy màn hình kết quả cùng danh sách từ sai. Nhập tự động quá nhanh cũng làm rơi ký tự; số WPM trong ảnh không đại diện tốc độ gõ thực tế. Chưa kiểm thử đầy đủ các chế độ, bộ gõ Telex/VNI hay thiết bị thật.

![Kết quả bản AI Studio trên LDPlayer](images/10-aistudio-ldplayer-ketqua.png)

## 8. Build lại tại repo và đẩy Git

Sau khi chép bản AI Studio vào repo và bổ sung version catalog, chạy `gradlew.bat assembleDebug testDebugUnitTest` tại gốc repo: BUILD SUCCESSFUL (41 tác vụ). Đã đẩy nhánh `main` lên GitHub, bao gồm commit bản AI Studio và cấu hình bỏ qua cache Kotlin.

![Git push thành công](images/11-git-push.png)

![Build và unit test tại repo](images/12-build-repo.png)