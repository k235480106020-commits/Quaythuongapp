# NHẬT KÝ THỰC HIỆN BÀI TẬP – LUCKY WHEEL

- **Sinh viên thực hiện**: Phan Văn Hải
- **MSSV**: K235480106020
- **Lớp**: 59KMT
- **Học phần**: Phát triển ứng dụng trên thiết bị di động (Android) – Mã học phần: **TEE0419**

---

## Giai đoạn 1: Xây dựng ý tưởng và prompt

### Mục tiêu
Xây dựng ứng dụng Android **Lucky Wheel – Vòng Quay May Mắn** phục vụ trao phần thưởng trong lớp học, sự kiện sinh viên và hoạt động Đoàn – Hội. Ứng dụng phải hoạt động offline, lưu dữ liệu trực tiếp trên thiết bị và đảm bảo tính minh bạch khi quay thưởng.

### Yêu cầu chính đã xác định trong prompt
- Package name: `com.phanvanhai.luckywheel`, Kotlin + Jetpack Compose + Material Design 3.
- Vòng quay vẽ bằng Canvas thực tế, kim chỉ cố định phía trên (12 giờ).
- Chọn kết quả bằng `SecureRandom` trước khi chạy hoạt ảnh và tính chính xác góc dừng.
- Hỗ trợ 2 chế độ: cho phép trúng lặp lại và không cho phép trúng lặp lại (xác suất theo trọng số `P(i) = q(i) / Σq(j)`).
- Quản lý phần thưởng (thêm/sửa/xóa/xóa tất cả + dữ liệu mẫu 8 mục).
- Lịch sử trúng thưởng và màn hình cài đặt đầy đủ.
- Lưu trữ offline bằng DataStore Preferences.

### Minh chứng chụp màn hình
> *(Chèn ảnh chụp màn hình bản phác thảo ý tưởng và prompt thực tế vào thư mục `images/` và gắn đường dẫn tại đây)*
>
> `![Ý tưởng và prompt](images/01_y_tuong_prompt.png)`

---

## Giai đoạn 2: Sinh mã nguồn bằng Google AI Studio

### Nội dung thực hiện
- Nhập prompt chi tiết vào Google AI Studio để sinh cấu trúc dự án Android Studio (`LuckyWheel/`).
- Kiểm tra danh sách file đã sinh: cấu hình Gradle (`settings.gradle.kts`, `build.gradle.kts`, `app/build.gradle.kts`), `AndroidManifest.xml`, tài nguyên `res/`, model, `WheelAlgorithm`, `LuckyWheelRepository`, `SoundEffectPlayer`, `LuckyWheelViewModel`, các màn hình Jetpack Compose và kiểm thử đơn vị `WheelAlgorithmTest.kt`.
- Rà soát thuật toán tính góc dừng (`computeTargetRotation` và `getIndexAtTopPointer`) để đảm bảo không lệch ô với kim chỉ.

### Minh chứng chụp màn hình
> *(Chèn ảnh chụp màn hình quá trình sinh mã nguồn và cấu trúc thư mục thực tế)*
>
> `![Sinh mã nguồn](images/02_sinh_ma_nguon.png)`

---

## Giai đoạn 3: Quản lý mã nguồn bằng GitHub

### Các bước cần thực hiện
1. Tạo repository mới tên `LuckyWheel` trên GitHub và chọn chế độ **Public**.
2. Khởi tạo Git cục bộ trong thư mục `LuckyWheel/`:
   ```bash
   git init
   git add .
   git commit -m "Initial commit: Lucky Wheel Android app"
   git branch -M main
   git remote add origin https://github.com/<tai-khoan-github>/LuckyWheel.git
   git push -u origin main
   ```
3. Kiểm tra lại trên trình duyệt đảm bảo toàn bộ mã nguồn, `README.md` và `nhatky.md` hiển thị đầy đủ.

### Minh chứng chụp màn hình
> *(Chèn ảnh chụp repository GitHub ở chế độ Public sau khi push thực tế)*
>
> `![GitHub Public](images/03_github_repository.png)`

---

## Giai đoạn 4: Biên dịch và chạy thử bằng Android Studio

### Các bước cần thực hiện
1. Clone repository về máy tính (hoặc giải nén thư mục `LuckyWheel`).
2. Mở bằng Android Studio và thực hiện **Gradle Sync**.
3. Chạy unit test `WheelAlgorithmTest` để kiểm chứng thuật toán chọn ô và góc dừng.
4. Thực hiện **Build → Build Bundle(s) / APK(s) → Build APK(s)** để xuất APK debug.
5. Cài đặt và kiểm thử thực tế 15 kịch bản (danh sách 8 phần thưởng, 1 phần thưởng, danh sách trống, thêm/sửa/xóa, quay nhiều lượt, chế độ không lặp lại, tắt mở lại ứng dụng, lịch sử, âm thanh, màn hình nhiều kích thước).

### Bảng ghi nhận kiểm thử thực tế (cập nhật sau khi chạy trên Android Studio)
| STT | Kịch bản kiểm thử | Trạng thái | Ghi chú |
|-----|-------------------|------------|---------|
| 1 | Mở ứng dụng lần đầu (8 phần thưởng mẫu) | Chưa chạy trên máy thật | Đã chuẩn bị sẵn `DefaultPrizes` |
| 2 | Quay với danh sách 8 phần thưởng | Chưa chạy trên máy thật | Cần đối chiếu ô dừng dưới kim |
| 3 | Quay khi chỉ có 1 phần thưởng | Chưa chạy trên máy thật | — |
| 4 | Quay khi danh sách trống | Chưa chạy trên máy thật | Phải hiện thông báo nhắc thêm |
| 5 | Thêm / sửa / xóa phần thưởng | Chưa chạy trên máy thật | — |
| 6 | Chế độ không trúng lặp lại & trừ số lượng | Chưa chạy trên máy thật | — |
| 7 | Đóng ứng dụng và mở lại (kiểm tra DataStore) | Chưa chạy trên máy thật | — |
| 8 | Xem và xóa lịch sử trúng thưởng | Chưa chạy trên máy thật | — |
| 9 | Tắt âm thanh và hiệu ứng pháo giấy | Chưa chạy trên máy thật | — |

### Minh chứng chụp màn hình
> *(Chèn ảnh chụp Android Studio Gradle Sync thành công, màn hình chạy thử trên máy ảo/điện thoại và màn hình Build APK)*
>
> `![Android Studio](images/04_android_studio_sync.png)`
> `![Chạy thử trên thiết bị](images/05_chay_thu_thiet_bi.png)`
