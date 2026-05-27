package re.dgnl.it211_session11_bai01.service;

public class ShippingFeeCalculator {

    public double calculateFee(double weightKg, double distanceKm) {
        // Kiểm tra điều kiện đầu vào không hợp lệ (Cân nặng hoặc khoảng cách <= 0)
        if (weightKg <= 0 || distanceKm <= 0) {
            throw new IllegalArgumentException("Weight and distance must be positive");
        }

        // 1. Tính phí cân nặng (Sử dụng Math.ceil để làm tròn lên cho các phân số lẻ của kg)
        double weightFee = 0;
        if (weightKg <= 1) {
            weightFee = 50000;
        } else {
            weightFee = 50000 + (Math.ceil(weightKg - 1) * 10000);
        }

        // 2. Tính phí khoảng cách (Tính lũy tiến theo các mức vượt ngưỡng)
        double distanceFee = 0;
        if (distanceKm < 10) {
            distanceFee = 0;
        } else if (distanceKm < 50) {
            // Phần vượt ngưỡng 10km đầu tiên nhân với đơn giá 5,000đ/km
            distanceFee = (distanceKm - 10) * 5000;
        } else {
            // Mốc cố định từ 10km đến dưới 50km (40km) là: 40 * 5000 = 200,000đ
            // Cộng thêm phần vượt ngưỡng từ 50km trở đi nhân với đơn giá 4,000đ/km
            distanceFee = 200000 + ((distanceKm - 50) * 4000);
        }

        return weightFee + distanceFee;
    }
}