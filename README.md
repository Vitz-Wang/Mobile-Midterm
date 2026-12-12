# StudentHub — Sổ sinh viên (Mobile Apps Development 503074, Mid-term)

Ứng dụng Android quản lý thông tin sinh viên dùng **Firebase Authentication + Cloud Firestore + Cloud Functions**.
Ba vai trò: `admin`, `manager`, `employee`. Giao diện theo concept "Stellar" (nền tím, nút hồng, thẻ pastel).

## Chức năng và phân quyền

| Nhóm | Chức năng | Admin | Manager | Employee |
|---|---|:-:|:-:|:-:|
| Tài khoản | Đăng nhập, đổi ảnh đại diện | ✔ | ✔ | ✔ |
| Người dùng | Xem danh sách, thêm (tên, tuổi, SĐT, Normal/Locked), sửa, xóa, lịch sử đăng nhập | ✔ | – | – |
| Sinh viên | Xem danh sách, trang chi tiết, tìm kiếm nhiều tiêu chí (từ khóa + trạng thái, lớp, ngành, giới tính), sắp xếp | ✔ | ✔ | ✔ (chỉ xem) |
| Sinh viên | Thêm, sửa, xóa | ✔ | ✔ | – |
| Chứng chỉ | Xem | ✔ | ✔ | ✔ |
| Chứng chỉ | Thêm, sửa, xóa | ✔ | ✔ | – |
| Nhập/xuất | Nhập, xuất sinh viên và chứng chỉ (CSV, Excel .xlsx) | ✔ | ✔ | – |

Admin do script tạo sẵn (xem bên dưới); chỉ admin tạo được tài khoản khác, không có màn hình đăng ký.
Mọi thao tác ghi đi qua Cloud Functions; Firestore Rules chặn ghi trực tiếp từ ứng dụng.

## Yêu cầu môi trường

- Android Studio (hoặc Android SDK) và **JDK 17+**
- **Node.js 22** và npm
- Máy ảo Android (AVD) **hoặc** điện thoại thật Android 8.0 trở lên (bật Gỡ lỗi USB). Cả hai dùng cùng bản build `emulatorDebug`.
- Lần đầu cần Internet để tải thư viện Gradle và npm.

## Chạy thử nghiệm bằng Firebase Emulator

**1. Cài thư viện backend (một lần)**

```bash
cd functions
npm install
```

**2. Khởi động Firebase Emulator** (giữ cửa sổ này mở trong suốt lúc chạy/trình diễn)

```bash
cd functions
npm run emulators
```

Lệnh này chạy `functions/scripts/start-emulators.js`, tự đặt mặc định `FUNCTIONS_DISCOVERY_TIMEOUT=60` (tránh lỗi timeout 10 giây làm Functions không nạp được và báo `NOT_FOUND` khi đăng nhập). Đợi dòng `All emulators ready` và xác nhận log có `Loaded functions definitions from source`. Cổng: Auth 9099, Firestore 8080, Functions 5001, giao diện quản trị 4000.

**3. Tạo dữ liệu mẫu** (cửa sổ terminal khác)

```bash
cd functions
npm run seed
```

Tạo 3 tài khoản, 6 sinh viên, 3 chứng chỉ.

**4. Build và cài ứng dụng**

```bash
./gradlew installEmulatorDebug          # Windows: gradlew.bat installEmulatorDebug
```

Hoặc mở thư mục bằng Android Studio, chọn build variant `emulatorDebug` rồi Run. (Nếu chỉ muốn xuất file APK mà chưa cài ngay: `gradlew.bat assembleEmulatorDebug`).

### Lần sau chạy nhanh trên máy thật qua USB (đã cấu hình mặc định)

Dự án đã đặt sẵn mặc định `emulatorHost=127.0.0.1` trong `gradle.properties` và `FUNCTIONS_DISCOVERY_TIMEOUT=60` trong `npm run emulators`. Các lần sau chỉ cần chạy:

```bat
:: Cửa sổ 1 (giữ mở): đợi "All emulators ready"
npm --prefix functions run emulators

:: Cửa sổ 2: tạo dữ liệu mẫu + mở cổng USB (nếu mới cắm cáp/khởi động lại máy)
npm --prefix functions run seed
tools\dien-thoai-usb.bat
```

Sau đó mở app **Sổ sinh viên · Thử nghiệm** trên điện thoại và đăng nhập (chỉ cần chạy `gradlew.bat installEmulatorDebug` khi sửa code hoặc chưa cài app).

### Điện thoại thật

Có hai cách nối. **Cách 1: Cáp USB (đã đặt làm mặc định, không cần Wi-Fi, không cần IP):**

1. `gradle.properties` đã có sẵn `emulatorHost=127.0.0.1`.
2. Cắm cáp, bật Gỡ lỗi USB, rồi chạy `tools\dien-thoai-usb.bat` (Windows). Tệp này chạy `adb -d reverse` cho cổng 9099, 8080, 5001.
3. **Chạy lại tệp này mỗi lần rút/cắm cáp hoặc khởi động lại điện thoại**, rồi mở lại app và đăng nhập.

Trên macOS/Linux tự gõ: `adb -d reverse tcp:9099 tcp:9099`, tương tự cho 8080 và 5001.

**Cách 2: Wi-Fi.** Firebase Emulator đã nghe trên mọi địa chỉ mạng (`firebase.json`), nên điện thoại chỉ cần cùng mạng Wi-Fi với máy tính:

1. Lấy IP LAN của máy tính (`ipconfig` trên Windows, `ifconfig`/`ip a` trên macOS/Linux), ví dụ `192.168.1.10`.
2. Sửa `emulatorHost=192.168.1.10` trong `gradle.properties` (hoặc build bằng `./gradlew installEmulatorDebug -PemulatorHost=192.168.1.10`).
3. Cho phép cổng 9099, 8080, 5001 qua tường lửa của máy tính và kiểm tra cả hai thiết bị cùng mạng (một số Wi-Fi công cộng chặn kết nối giữa các thiết bị).

### Máy ảo (AVD)

Vì `gradle.properties` đang đặt mặc định `emulatorHost=127.0.0.1` cho điện thoại thật, khi chạy trên máy ảo (AVD) hãy comment/xóa dòng `emulatorHost=127.0.0.1` trong `gradle.properties` (ứng dụng sẽ tự dùng `10.0.2.2`) hoặc build bằng `./gradlew installEmulatorDebug -PemulatorHost=10.0.2.2`.

Lưu ý: đổi `emulatorHost` thì phải build/cài lại ứng dụng. Emulator chỉ phục vụ trong lúc demo, không thay cho Firebase thật.

## Tài khoản đăng nhập thử nghiệm (chỉ dùng với Emulator)

| Vai trò | Email | Mật khẩu |
|---|---|---|
| Admin | `admin@example.test` | `DemoStudent!2026` |
| Manager | `manager@example.test` | `DemoStudent!2026` |
| Employee | `employee@example.test` | `DemoStudent!2026` |

## Tệp mẫu để nhập

`samples/students.csv`, `samples/certificates.csv` (CSV UTF-8, tối đa 200 dòng mỗi lần, ngày dạng `yyyy-MM-dd`).
Trong màn hình Nhập/xuất có nút lưu tệp mẫu CSV.

## Kiểm thử tự động

```bash
cd functions
npm test                                              # kiểm tra validation
npx firebase emulators:exec --project demo-student-manager "npm run test:integration"   # tích hợp với Emulator
./gradlew testEmulatorDebugUnitTest                   # JUnit cho CSV/XLSX và validation (từ thư mục gốc)
```

Kết quả kiểm thử đã ghi nhận nằm trong `docs/TESTING.md`.

## Chạy trên Firebase thật (tùy chọn)

1. Tạo dự án Firebase, bật Email/Password Auth, Firestore và Functions (Functions cần gói Blaze).
2. Đặt `google-services.json` vào `app/` (tệp bị `.gitignore`, không đưa vào mã nguồn).
3. Triển khai: `firebase deploy --only functions,firestore`.
4. Tạo Admin đầu tiên: đặt biến môi trường `GCLOUD_PROJECT`, `ADMIN_EMAIL`, `ADMIN_PASSWORD` rồi chạy `npm run bootstrap` trong `functions/`.
5. Build variant `productionDebug`.

## Cấu trúc

```
app/src/main/java/vn/edu/studentmanager/   Activity, Fragment, Repository, tiện ích CSV/XLSX
app/src/main/res/                          Giao diện (layout, theme, màu)
functions/                                 Cloud Functions, validation, script seed/bootstrap
firestore.rules, firestore.indexes.json    Quy tắc và chỉ mục Firestore
docs/                                      Kiến trúc, kiểm thử, chuẩn bị nộp bài
samples/                                   CSV mẫu
```
