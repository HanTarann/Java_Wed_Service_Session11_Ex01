# BÀI LÀM: KIỂM THỬ CHỨC NĂNG TÍNH PHÍ VẬN CHUYỂN

## PHẦN 1: PHÂN TÍCH LOGIC CÁC LỖI TRONG MÃ NGUỒN CŨ

Dựa trên các quy tắc nghiệp vụ (Business Rules) được giao, mã nguồn ban đầu của lớp `ShippingFeeCalculator` đang gặp phải 3 lỗi logic nghiêm trọng dẫn đến việc tính toán sai chi phí:

### 1. Lỗi tính cân nặng số lẻ (Dùng sai hàm làm tròn)
- **Quy tắc nghiệp vụ:** Mỗi kg tiếp theo (hoặc phân số của kg) tính thêm 10.000 VND. Điều này có nghĩa là khi cân nặng vượt quá 1kg, bất kỳ phần lẻ nào (ví dụ: 0.5kg, 0.3kg) cũng phải được **làm tròn lên** thành 1kg để tính phí.
- **Lỗi logic trong code cũ:** Hệ thống sử dụng hàm làm tròn xuống: `Math.floor(weightKg - 1)`.
- **Hệ quả thực tế:** Khi gói hàng nặng 1.5kg, phần vượt ngưỡng là `1.5 - 1 = 0.5kg`. Hàm `Math.floor(0.5)` sẽ trả về `0.0`. Do đó, hệ thống hoàn toàn bỏ qua phần cân nặng lẻ, tính sai phí thành: 50.000 + 0 = 50.000 VND (Hụt mất 10.000 VND của khách).

### 2. Lỗi tính phí khoảng cách theo kiểu nhân trực tiếp (Sai bản chất lũy tiến)
- **Quy tắc nghiệp vụ:** Khoảng cách từ 10km đến dưới 50km tính **thêm** 5.000 VND/km. Từ "thêm" biểu thị đây là khoảng phụ thu lũy tiến (chỉ tính tiền trên số km vượt ngưỡng tương ứng), chứ không phải lấy toàn bộ quãng đường nhân với đơn giá.
- **Lỗi logic trong code cũ:** Đoạn code lấy trực tiếp tổng số km nhân thẳng với đơn giá: `distanceKm * 5000` hoặc `distanceKm * 4000`.
- **Hệ quả thực tế:** Nếu đơn hàng vận chuyển 49km, phí khoảng cách bị đẩy lên tới: 49 x 5.000 = 245.000 VND. Trong khi bản chất đúng là: 10km đầu miễn phí, chỉ phụ thu cho 39km vượt ngưỡng (39 x 5.000 = 195.000 VND). Code cũ làm chi phí vọt lên quá cao.

### 3. Lỗi bất hợp lý tại các điểm biên (10km và 50km)
- **Quy tắc nghiệp vụ:** Từ 50km trở lên tính thêm 4.000 VND/km (Giá rẻ hơn cho cung đường xa).
- **Lỗi logic trong code cũ:** Do nhân trực tiếp toàn bộ quãng đường, dẫn đến việc đi 49km (áp giá 5.000) đắt hơn đi đúng biên 50km (áp giá 4.000).
- **Hệ quả thực tế:**
    - Phí khoảng cách tại 49km (code cũ): 49 x 5.000 = 245.000 VND.
    - Phí khoảng cách tại 50km (code cũ): 50 x 4.000 = 200.000 VND.
    - Điều này tạo ra lỗ hổng logic nghiêm trọng: Đi quãng đường xa hơn nhưng tổng chi phí trả lại rẻ hơn đường ngắn.