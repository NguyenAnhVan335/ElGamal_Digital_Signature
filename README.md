<div align="center">

# ElGamal_Digital_Signature

**Ứng dụng ký số và xác thực tính toàn vẹn tệp tin sử dụng thuật toán ElGamal kết hợp hàm băm SHA-256**

*Sản phẩm môn học: **An ninh mạng***  
*Giảng viên hướng dẫn: **TS. Phạm Văn Hiệp***

![Java](https://img.shields.io/badge/Java-ED8B00?style=for-the-badge&logo=openjdk&logoColor=white)
![Java Swing](https://img.shields.io/badge/UI-Java_Swing-007396?style=for-the-badge&logo=java&logoColor=white)
![Cryptography](https://img.shields.io/badge/Signature-ElGamal-8E44AD?style=for-the-badge)
![Hash](https://img.shields.io/badge/Hash-SHA--256-2C3E50?style=for-the-badge)
![Architecture](https://img.shields.io/badge/Architecture-MVC-6C757D?style=for-the-badge)
![Status](https://img.shields.io/badge/Status-Completed-brightgreen?style=for-the-badge)

</div>

---

## 📖 Giới thiệu

**ElGamal_Digital_Signature** là ứng dụng desktop được phát triển bằng **Java Swing** theo kiến trúc **MVC**, nhằm minh họa và hiện thực hóa cơ chế **chữ ký số ElGamal** kết hợp hàm băm mật mã **SHA-256**.

Ứng dụng cho phép người dùng sinh cặp khóa công khai/bí mật, ký số trực tiếp lên nhiều định dạng tài liệu văn phòng phổ biến (`.txt`, `.docx`, `.pdf`, Excel) và kiểm tra tính xác thực, toàn vẹn của tệp tin—giúp phát hiện ngay lập tức mọi thay đổi hoặc chỉnh sửa trái phép đối với dữ liệu gốc.

---

## ✨ Tính năng chính

* **Quản lý & Sinh khóa ElGamal:** Tự động sinh cặp tham số khóa gồm khóa công khai `(p, g, y)` và khóa bí mật `x`, hoặc nhập/lưu khóa phục vụ ký và xác thực.
* **Băm dữ liệu với SHA-256:** Chuyển đổi nội dung tài liệu thành chuỗi băm đại diện có độ dài cố định trước khi ký, giúp tối ưu tốc độ và đảm bảo độ nhạy cao trước mọi thay đổi dù chỉ 1 bit.
* **Ký số đa định dạng:** Hỗ trợ đọc nội dung và tạo cặp chữ ký `(r, s)` cho các định dạng tệp phổ biến:
  * Văn bản thuần (`.txt`)
  * Tài liệu Word (`.docx`)
  * Tài liệu PDF (`.pdf`)
  * Bảng tính Excel (`.xlsx` / `.xls`)
* **Kiểm tra chữ ký & Xác thực toàn vẹn:** Đối chiếu tệp tin, chữ ký `(r, s)` và khóa công khai `(p, g, y)` để trả về kết quả rõ ràng (*chữ ký hợp lệ / tệp đã bị thay đổi hoặc sai khóa*).
* **Giao diện Java Swing trực quan:** Bố cục tách biệt rõ ràng giữa khu vực tạo khóa, ký văn bản và xác minh chữ ký; tách luồng giao diện và xử lý nghiệp vụ theo mô hình **MVC**.

---

## 🧠 Cơ sở thuật toán & Luồng hoạt động

```mermaid
flowchart LR
    subgraph KEY ["1. Sinh khóa"]
        K1["Chọn số nguyên tố p, phần tử sinh g<br/>Chọn khóa bí mật x"] --> K2["y = g^x mod p<br/>Công khai: (p, g, y) | Bí mật: x"]
    end

    subgraph SIGN ["2. Ký số tệp tin"]
        S1["Tệp gốc M<br/>(.txt/.docx/.pdf/Excel)"] --> S2["H = SHA-256(M)"]
        S2 --> S3["Chọn k ngẫu nhiên,<br/>gcd(k, p-1) = 1"]
        S3 --> S4["r = g^k mod p<br/>s = k⁻¹ · (H - x·r) mod (p-1)"]
    end

    subgraph VERIFY ["3. Xác thực"]
        V1["Tệp nhận M' + (r, s)<br/>+ khóa (p, g, y)"] --> V2["Kiểm tra 0 < r < p<br/>và 0 < s < p-1"]
        V2 --> V3["So sánh:<br/>g^H' ≡ y^r · r^s (mod p)"]
    end

    KEY --> SIGN --> VERIFY
```

* **Sinh khóa:** Chọn số nguyên tố lớn `p`, phần tử sinh `g` và khóa bí mật `x` (`1 < x < p - 1`). Tính khóa công khai `y = g^x mod p`.
* **Ký số:** Tính giá trị băm `H = SHA-256(M)`, chọn số ngẫu nhiên `k` sao cho `1 < k < p - 1` và `gcd(k, p - 1) = 1`, sau đó tính:
  * `r = g^k mod p`
  * `s = k⁻¹ · (H - x · r) mod (p - 1)` *(nếu `s = 0` thì chọn lại `k`)*
* **Xác minh:** Kiểm tra điều kiện biên `0 < r < p` và `0 < s < p - 1`, tính lại `H' = SHA-256(M')` rồi đối chiếu `g^H' mod p == (y^r · r^s) mod p`.

---

## 🏗️ Công nghệ sử dụng

| Thành phần | Công nghệ |
| :--- | :--- |
| **Ngôn ngữ** | Java (JDK 17+) |
| **Giao diện (UI)** | Java Swing |
| **Mật mã học** | Chữ ký số ElGamal (`BigInteger`) & hàm băm `SHA-256` (`MessageDigest`) |
| **Kiến trúc** | MVC (Model - View - Controller) |
| **Đọc/xuất tệp** | `.txt`, `.docx`, `.pdf`, Excel *(cập nhật tên thư viện thực tế nếu dùng Apache POI, PDFBox...)* |
| **Quản lý mã nguồn** | Git & GitHub |

---

## 🗂️ Cấu trúc dự án (MVC)

```text
ElGamal_Digital_Signature/
├── src/
│   ├── model/        # Logic thuật toán ElGamal, SHA-256 và xử lý đọc/ghi tệp
│   ├── view/         # Các màn hình / form giao diện Java Swing
│   ├── controller/   # Điều phối sự kiện giữa View và Model
│   └── Main.java     # Điểm khởi chạy ứng dụng
├── lib/              # Thư viện phụ thuộc (nếu không dùng Maven/Gradle)
└── README.md
```

---

## 🚀 Hướng dẫn cài đặt và chạy dự án

### 1. Yêu cầu môi trường
* **JDK:** Phiên bản 17 trở lên *(hoặc phiên bản tương thích với cấu hình dự án)*.
* **IDE:** IntelliJ IDEA / NetBeans / Eclipse / Visual Studio Code.

### 2. Các bước chạy
```bash
# Bước 1: Clone repository
git clone [https://github.com/NguyenAnhVan335/ElGamal_Digital_Signature.git](https://github.com/NguyenAnhVan335/ElGamal_Digital_Signature.git)

# Bước 2: Di chuyển vào thư mục dự án
cd ElGamal_Digital_Signature
```

1. Mở dự án bằng IDE Java (đảm bảo đã nạp đầy đủ thư viện đọc `.docx`/`.pdf`/Excel trong `pom.xml`, `build.gradle` hoặc thư mục `lib/`).
2. Chạy lớp khởi động chính (`Main.java`).
3. Trên giao diện ứng dụng:
   * Tạo (hoặc nhập) cặp khóa ElGamal.
   * Chọn tệp cần ký (`.txt`, `.docx`, `.pdf`, Excel) → thực hiện **Ký số** và lưu chữ ký `(r, s)`.
   * Chọn lại tệp (hoặc tệp đã bị chỉnh sửa thử) kèm chữ ký và khóa công khai → nhấn **Xác thực** để kiểm tra kết quả.

---


## 👥 Thông tin học phần & Tác giả

* **Học phần:** An ninh mạng
* **Đơn vị:** Trường Đại học Công nghiệp Hà Nội (HaUI)
* **Giảng viên hướng dẫn:** TS. Phạm Văn Hiệp
* **Thực hiện:**
  * **Nguyễn Ánh Vân** 

---

