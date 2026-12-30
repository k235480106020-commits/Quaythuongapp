# Lucky Wheel – Vòng Quay May Mắn

## 1. Tên dự án
**Lucky Wheel – Vòng Quay May Mắn** (`com.phanvanhai.luckywheel`)

## 2. Giới thiệu ứng dụng
Lucky Wheel là ứng dụng Android hoạt động hoàn toàn **offline** (không cần đăng nhập, không cần máy chủ, không cần Internet), hỗ trợ người tổ chức tạo danh sách phần thưởng và quay chọn ngẫu nhiên minh bạch trong các chương trình trao thưởng, trò chơi tập thể, lớp học, sự kiện sinh viên và hoạt động Đoàn – Hội.

## 3. Mục tiêu xây dựng
- Xây dựng ứng dụng vòng quay may mắn hoạt động thực tế, có thể biên dịch thành APK bằng Android Studio.
- Đảm bảo thuật toán quay chính xác: lựa chọn kết quả **trước** khi chạy hoạt ảnh và dừng kim chỉ **đúng ô** đã chọn.
- Lưu trữ dữ liệu bền vững trên thiết bị bằng Jetpack DataStore Preferences.
- Giao diện hiện đại theo Material Design 3, dễ thao tác trên điện thoại Android.

## 4. Chức năng chính
- **Vòng quay may mắn (Canvas thực tế)**: tự động chia đều số ô theo danh sách phần thưởng, màu sắc xen kẽ (tím, cam, vàng, xanh), viền đèn, bóng đổ, kim chỉ cố định tại vị trí 12 giờ.
- **Hoạt ảnh mượt và chính xác**: quay 5–8 vòng trong khoảng 4,2–5,8 giây với đường cong giảm tốc tự nhiên (`CubicBezierEasing`), khóa nút quay chống nhấn đúp.
- **Hộp thoại chúc mừng**: hiển thị lớn tên phần thưởng, hiệu ứng phóng to nhẹ và pháo giấy (confetti) có thể bật/tắt.
- **Quản lý phần thưởng**: thêm, chỉnh sửa tên và số lượng, xóa từng mục (có hộp thoại xác nhận), xóa toàn bộ danh sách (có xác nhận), hiển thị số lượng còn lại và xác suất trúng thưởng.
- **Hai chế độ quay**:
  - Cho phép trúng lặp lại (xác suất bằng nhau giữa các ô).
  - Không cho phép trúng lặp lại (xác suất có trọng số `P(i) = q(i) / Σq(j)`, trừ dần số lượng sau mỗi lượt và loại khỏi vòng quay khi về `0`).
- **Lịch sử trúng thưởng**: lưu số thứ tự lượt quay, tên phần thưởng, ngày giờ, trạng thái; lượt mới nhất hiển thị đầu tiên; hỗ trợ xóa lịch sử có xác nhận.
- **Cài đặt**: bật/tắt âm thanh (`ToneGenerator` offline), bật/tắt pháo giấy, chọn chế độ quay, đặt lại 8 phần thưởng mẫu, xóa toàn bộ lịch sử.

## 5. Công nghệ sử dụng
- Ngôn ngữ: **Kotlin 2.0.21**
- Giao diện: **Jetpack Compose** & **Material Design 3** (Compose BOM `2024.10.01`)
- Kiến trúc: **MVVM** (`ViewModel` + `StateFlow`)
- Lưu trữ cục bộ: **Jetpack DataStore Preferences 1.1.1** + `org.json`
- Thuật toán ngẫu nhiên: `java.security.SecureRandom`
- Âm thanh offline: `android.media.ToneGenerator`
- Build system: **Gradle 8.9** / **Android Gradle Plugin 8.7.3** (`compileSdk 35`, `minSdk 24`)

## 6. Cấu trúc dự án
```text
LuckyWheel/
├── app/
│   ├── src/
│   │   ├── main/
│   │   │   ├── java/com/phanvanhai/luckywheel/
│   │   │   │   ├── MainActivity.kt
│   │   │   │   ├── model/LuckyWheelModels.kt
│   │   │   │   ├── data/
│   │   │   │   │   ├── WheelAlgorithm.kt
│   │   │   │   │   ├── LuckyWheelRepository.kt
│   │   │   │   │   └── SoundEffectPlayer.kt
│   │   │   │   ├── viewmodel/LuckyWheelViewModel.kt
│   │   │   │   └── ui/
│   │   │   │       ├── LuckyWheelScreen.kt
│   │   │   │       ├── PrizeManagementScreen.kt
│   │   │   │       ├── HistoryScreen.kt
│   │   │   │       ├── SettingsScreen.kt
│   │   │   │       ├── components/
│   │   │   │       │   ├── LuckyWheelCanvas.kt
│   │   │   │       │   ├── WinnerDialog.kt
│   │   │   │       │   └── ConfirmDialog.kt
│   │   │   │       └── theme/Theme.kt
│   │   │   ├── res/
│   │   │   │   ├── drawable/ic_launcher_foreground.xml
│   │   │   │   └── values/{strings,colors,themes}.xml
│   │   │   └── AndroidManifest.xml
│   │   └── test/java/com/phanvanhai/luckywheel/WheelAlgorithmTest.kt
│   ├── build.gradle.kts
│   └── proguard-rules.pro
├── gradle/wrapper/gradle-wrapper.properties
├── build.gradle.kts
├── settings.gradle.kts
├── gradle.properties
├── README.md
├── nhatky.md
└── images/
```

## 7. Hướng dẫn cài đặt Android Studio
1. Tải và cài đặt **Android Studio** phiên bản mới nhất (Ladybug / Meerkat trở lên) tại trang chủ Android Developers.
2. Trong quá trình cài đặt, chọn **Android SDK**, **Android SDK Platform 35**, **Android Virtual Device (AVD)**.
3. Đảm bảo JDK **17** được cấu hình trong `Settings → Build, Execution, Deployment → Build Tools → Gradle → Gradle JDK`.

## 8. Hướng dẫn chạy ứng dụng
1. Mở Android Studio → chọn **Open** → trỏ tới thư mục `LuckyWheel`.
2. Đợi Android Studio chạy **Gradle Sync** hoàn tất. (Nếu chưa có `gradlew`, Android Studio sẽ tự tạo Gradle Wrapper theo cấu hình `gradle-wrapper.properties` khi đồng bộ.)
3. Chạy kiểm thử đơn vị (tuỳ chọn): mở `WheelAlgorithmTest.kt` và nhấn biểu tượng **Run**.
4. Chọn máy ảo (AVD API 24–35) hoặc điện thoại thật đã bật **USB Debugging** → nhấn **Run ▶**.
5. Để xuất file cài đặt APK: vào **Build → Build Bundle(s) / APK(s) → Build APK(s)**, sau đó lấy file tại `app/build/outputs/apk/debug/app-debug.apk`.

## 9. Hướng dẫn sử dụng
1. **Quay thưởng**: tại tab **Vòng quay**, nhấn **QUAY NGAY**. Sau khi vòng quay dừng, xem tên phần thưởng và chọn **ĐÓNG** hoặc **QUAY TIẾP**.
2. **Quản lý phần thưởng**: vào tab **Phần thưởng** để thêm mới (tên + số lượng, bỏ trống nếu không giới hạn), sửa, xóa từng mục hoặc xóa tất cả.
3. **Xem lịch sử**: vào tab **Lịch sử** để xem lại thứ tự lượt quay, thời gian và trạng thái; nhấn biểu tượng thùng rác để xóa toàn bộ lịch sử.
4. **Cài đặt**: vào tab **Cài đặt** để bật/tắt âm thanh, hiệu ứng pháo giấy, chuyển đổi chế độ cho phép / không cho phép trúng lặp lại, hoặc đặt lại 8 phần thưởng mẫu.

## 10. Thông tin tác giả
- **Họ và tên**: Phan Văn Hải
- **MSSV**: K235480106020
- **Lớp**: 59KMT
- **Học phần**: Phát triển ứng dụng trên thiết bị di động (Android)
- **Mã học phần**: TEE0419
