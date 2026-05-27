package re.dgnl.it211_session11_bai01.service;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class ShippingFeeCalculatorTest {

    private ShippingFeeCalculator calculator;

    @BeforeEach
    void setUp() {
        // Khởi tạo đối tượng calculator trước khi chạy mỗi kịch bản test
        calculator = new ShippingFeeCalculator();
    }

    @Test
    @DisplayName("Kịch bản 1: Cân nặng <= 1kg, khoảng cách nhỏ hơn 10km")
    void testWeightLessThanOneKgAndShortDistance() {
        // Cân nặng 0.8kg (tính mốc 50,000) + Khoảng cách 6km (0đ phụ thu) = 50,000
        double fee = calculator.calculateFee(0.8, 6.0);
        assertThat(fee).isEqualTo(50000.0);
    }

    @Test
    @DisplayName("Kịch bản 2: Cân nặng lớn hơn 1kg (số nguyên), khoảng cách từ 10km đến dưới 50km")
    void testIntegerWeightAndMediumDistance() {
        // Cân nặng 4kg: 50,000 + (3 * 10,000) = 80,000
        // Khoảng cách 25km: vượt ngưỡng 10km là 15km -> 15 * 5,000 = 75,000
        // Tổng dự kiến: 80,000 + 75,000 = 155,000
        double fee = calculator.calculateFee(4.0, 25.0);
        assertThat(fee).isEqualTo(155000.0);
    }

    @Test
    @DisplayName("Kịch bản 3: Cân nặng là số lẻ (1.5kg), khoảng cách lớn hơn 50km")
    void testDecimalWeightAndLongDistance() {
        // Cân nặng lẻ 1.5kg: làm tròn lên thành thừa 1kg -> 50,000 + 10,000 = 60,000
        // Khoảng cách 55km: 200,000 mốc giữa + 5km vượt mốc 50 (5 * 4,000 = 20,000) = 220,000
        // Tổng dự kiến: 60,000 + 220,000 = 280,000
        double fee = calculator.calculateFee(1.5, 55.0);
        assertThat(fee).isEqualTo(280000.0);
    }

    @Test
    @DisplayName("Kịch bản 4: Kiểm thử chính xác tại các điểm giá trị biên khoảng cách (đúng 10km và đúng 50km)")
    void testBoundaryValues() {
        // Điểm biên đúng 10km: Cân nặng 1kg (50,000) + Khoảng cách đúng mốc 10km (0đ phụ thu) = 50,000
        double feeAt10km = calculator.calculateFee(1.0, 10.0);
        assertThat(feeAt10km).isEqualTo(50000.0);

        // Điểm biên đúng 50km: Cân nặng 1kg (50,000) + Khoảng cách đúng mốc 50km (200,000đ phụ thu mốc giữa) = 250,000
        double feeAt50km = calculator.calculateFee(1.0, 50.0);
        assertThat(feeAt50km).isEqualTo(250000.0);
    }

    @Test
    @DisplayName("Kịch bản 5: Đầu vào không hợp lệ (<= 0) ném lỗi IllegalArgumentException")
    void testInvalidInputThrowsException() {
        // Kiểm tra khi truyền cân nặng bằng 0
        assertThatThrownBy(() -> calculator.calculateFee(0.0, 20.0))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("Weight and distance must be positive");

        // Kiểm tra khi truyền khoảng cách âm
        assertThatThrownBy(() -> calculator.calculateFee(2.5, -5.0))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("Weight and distance must be positive");
    }
}