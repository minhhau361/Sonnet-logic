<div align="center">

<img src="docs/icon.png" width="112" alt="Sonnet Logic">

# Sonnet Logic

**Ứng dụng Android native thống kê chuỗi `L` / `H`, chạy hoàn toàn trên máy**

[![Kotlin](https://img.shields.io/badge/Kotlin-2.0.21-7F52FF?logo=kotlin&logoColor=white)](https://kotlinlang.org)
[![Jetpack Compose](https://img.shields.io/badge/Jetpack%20Compose-BOM%202024.12-4285F4?logo=jetpackcompose&logoColor=white)](https://developer.android.com/jetpack/compose)
![Android](https://img.shields.io/badge/Android-8.0%2B%20(API%2026)-3DDC84?logo=android&logoColor=white)

</div>

> [!WARNING]
> Đây là công cụ kiểm chứng logic, **không phải AI** và **không dự đoán được kết quả ngẫu nhiên**.
> Với xúc xắc công bằng, các ván độc lập với nhau nên lịch sử không cho biết ván sau. Đừng dùng để đặt cược.

## ✨ Tính năng

| | |
|---|---|
| 📊 **Bảng Đường Rồng & Bảng Hạt** | 6 hàng, 4 kiểu bảng, chỉnh tỉ lệ chia và cỡ ô |
| 🔵 **Lịch sử hạt** | Hiển thị 15 hạt gần nhất, có hoàn tác và xoá |
| 🎯 **Khung tỉ lệ** | 8 kiểu hiển thị, 6 animation "thinking" |
| 🎨 **Giao diện** | 14 theme, 4 icon launcher đổi ngay trong app |
| 🎛️ **Tuỳ biến** | Kiểu, vị trí, bố cục nút, mật độ, tỉ lệ UI 85–115% |
| 🔒 **Riêng tư** | Không xin quyền nào, không kết nối mạng, lưu bằng SharedPreferences |

## 🧮 Cách tính

Cần tối thiểu **10 phiên**, chỉ xét **100 phiên gần nhất**. Hai phía `Tài (H)` và `Xỉu (L)` cùng bắt đầu từ 1 điểm:

1. **Xu hướng gần đây**: 10 ván cuối, ván càng mới trọng số càng cao (0.1 → 1.0).
2. **Cầu bệt / cầu đảo**: xét 4 ván cuối. Bệt cộng 1 điểm cho phía đang bệt, đảo cộng 1 điểm cho phía ngược ván cuối.
3. **Hồi quy trung bình**: từ 20 phiên, phía chiếm dưới 45% được cộng 0.5 điểm.

Tỉ lệ hiển thị là phần trăm điểm của mỗi phía. Đây là điểm heuristic, **không phải xác suất thắng**.

## 🚀 Build APK

### GitHub Codespaces

```bash
# Container tự cài Android SDK khi tạo. Nếu Codespace có sẵn từ trước:
# Ctrl+Shift+P → "Codespaces: Rebuild Container"
./gradlew assembleDebug
```

APK nằm tại `app/build/outputs/apk/debug/app-debug.apk`. Chuột phải vào file → **Download**.

### GitHub Actions

Push lên `main` → tab **Actions** → **Build APK** → tải artifact `SonnetLogic-apk`.

### Android Studio

Mở thư mục gốc (JDK 17, Android SDK 35) rồi bấm **Run**.

> [!NOTE]
> Bản debug được ký bằng khoá riêng của từng máy build. Nếu cài đè báo lỗi chữ ký, hãy gỡ bản cũ trước (lịch sử trong app sẽ mất).

## 🗂️ Cấu trúc

```text
app/src/main/java/com/sonnetlogic/app/
├── MainActivity.kt          # Điểm vào
├── logic/                   # Thuật toán thuần Kotlin, không phụ thuộc Android
│   ├── PredictionEngine.kt
│   └── RoadLogic.kt
├── model/                   # Cài đặt và các tuỳ chọn
├── data/                    # Lưu trữ, đổi icon launcher
└── ui/
    ├── SonnetLogicApp.kt    # Màn hình chính và state
    ├── components/          # Bảng, hạt, khung tỉ lệ, cụm nút, splash…
    ├── settings/            # Màn hình Cài đặt
    └── theme/               # Bảng màu 14 theme
```

**Package ID:** `com.sonnetlogic.app` · **Phiên bản:** 2.0
