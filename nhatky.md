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

<img width="1917" height="1078" alt="image" src="https://github.com/user-attachments/assets/fefcde47-4c67-4387-9e1a-bb91a76fde24" />

<img width="1907" height="1078" alt="image" src="https://github.com/user-attachments/assets/102cc689-cb9a-4f99-b9fa-a81bab71a806" />

Chat tạo prompt 
## Giai đoạn 2: Sinh mã nguồn bằng Google AI Studio

### Nội dung thực hiện
- Nhập prompt chi tiết vào Google AI Studio để sinh cấu trúc dự án Android Studio (`LuckyWheel/`).
- Kiểm tra danh sách file đã sinh: cấu hình Gradle (`settings.gradle.kts`, `build.gradle.kts`, `app/build.gradle.kts`), `AndroidManifest.xml`, tài nguyên `res/`, model, `WheelAlgorithm`, `LuckyWheelRepository`, `SoundEffectPlayer`, `LuckyWheelViewModel`, các màn hình Jetpack Compose và kiểm thử đơn vị `WheelAlgorithmTest.kt`.
- Rà soát thuật toán tính góc dừng (`computeTargetRotation` và `getIndexAtTopPointer`) để đảm bảo không lệch ô với kim chỉ.
  
<img width="1912" height="1078" alt="image" src="https://github.com/user-attachments/assets/ded0d4df-29b7-4fcc-b20f-64a107452932" />


<img width="1917" height="1078" alt="image" src="https://github.com/user-attachments/assets/a39f4a57-5fef-4f13-a231-9bb48c990036" />

Yêu cầu Google AI Studio thực hiện prompt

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

<img width="1917" height="1078" alt="image" src="https://github.com/user-attachments/assets/f82e8695-c515-414d-b8aa-d0b55c56295b" />

<img width="1917" height="1078" alt="image" src="https://github.com/user-attachments/assets/b9c22c00-fa5a-4172-a479-e987d582b728" />

Đăng nhập và tạo repo

<img width="1917" height="1078" alt="image" src="https://github.com/user-attachments/assets/187f7e38-16ce-44c0-b536-7faac147690f" />

Đẩy dự án lên github

## Giai đoạn 4: Biên dịch và chạy thử bằng Android Studio

<img width="1917" height="1078" alt="image" src="https://github.com/user-attachments/assets/f69027cd-6de5-4efd-92dd-2f8d701f8ef0" />

Cài đặt Android Studio 

### Các bước cần thực hiện
1. Clone repository về máy tính (hoặc giải nén thư mục `LuckyWheel`).

2. Mở bằng Android Studio và thực hiện **Gradle Sync**.

<img width="1917" height="1078" alt="image" src="https://github.com/user-attachments/assets/1e603de0-00cc-4116-94ad-f7604de15039" />

3. Chạy unit test `WheelAlgorithmTest` để kiểm chứng thuật toán chọn ô và góc dừng.

4. Thực hiện **Build → Build Bundle(s) / APK(s) → Build APK(s)** để xuất APK debug.

<img width="1917" height="1078" alt="image" src="https://github.com/user-attachments/assets/3844268a-eaf5-41b2-ae9e-d4c42c757d6d" />

Build file APK

5. Cài đặt và kiểm thử thực tế 15 kịch bản (danh sách 8 phần thưởng, 1 phần thưởng, danh sách trống, thêm/sửa/xóa, quay nhiều lượt, chế độ không lặp lại, tắt mở lại ứng dụng, lịch sử, âm thanh, màn hình nhiều kích thước).



Cài đặt máy ảo 

<img width="1917" height="1078" alt="image" src="https://github.com/user-attachments/assets/3d836e26-41e5-45fc-82dc-794332e712dc" />

Tạo máy ảo 


<img width="1917" height="1078" alt="image" src="https://github.com/user-attachments/assets/31779200-2ee8-4fa2-b296-b30d52094700" />


Chạy thử máy ảo


<img width="1917" height="1078" alt="image" src="https://github.com/user-attachments/assets/cb1f9252-65fe-4d17-b32e-ed0f862760fa" />



Mở ứng dụng lần đầu (8 phần thưởng mẫu)

<img width="1917" height="1078" alt="image" src="https://github.com/user-attachments/assets/030bb093-ed22-4ae3-8460-99295d754368" />

Quay với danh sách 8 phần thưởng

<img width="1917" height="1078" alt="image" src="https://github.com/user-attachments/assets/daa269ef-20e4-4c67-9f48-5e15e9b703a1" />

Quay khi danh sách trống

<img width="1917" height="1078" alt="image" src="https://github.com/user-attachments/assets/eef8d06c-e142-490f-9cfb-15bde486a225" />

Thêm / sửa / xóa phần thưởng

<img width="1917" height="1078" alt="image" src="https://github.com/user-attachments/assets/6bf75342-13fe-4d85-aef4-bee4242b9055" />

Chế độ không trúng lặp lại & trừ số lượng

<img width="1917" height="1078" alt="image" src="https://github.com/user-attachments/assets/d7519ac1-df53-4924-9684-f7718a6d8c7b" />


Xem và xóa lịch sử trúng thưởng

<img width="1917" height="1078" alt="image" src="https://github.com/user-attachments/assets/961a2376-414a-410d-895b-c379dfeeb3f2" />
