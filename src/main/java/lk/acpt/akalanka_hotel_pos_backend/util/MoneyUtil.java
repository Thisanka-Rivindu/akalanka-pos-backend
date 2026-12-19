package lk.acpt.akalanka_hotel_pos_backend.util;

import java.math.BigDecimal;
import java.math.RoundingMode;

/** Money helpers. All amounts are Sri Lankan Rupees (Rs.), 2 decimal places, HALF_UP. */
public final class MoneyUtil {

    public static final int SCALE = 2;
    public static final int QTY_SCALE = 3;
    private static final BigDecimal HUNDRED = BigDecimal.valueOf(100);

    private MoneyUtil() {
    }

    public static BigDecimal scale(BigDecimal value) {
        return (value == null ? BigDecimal.ZERO : value).setScale(SCALE, RoundingMode.HALF_UP);
    }

    public static BigDecimal zero() {
        return BigDecimal.ZERO.setScale(SCALE, RoundingMode.HALF_UP);
    }

    /** {@code amount × percent / 100}, rounded to 2 decimal places. */
    public static BigDecimal percentOf(BigDecimal amount, BigDecimal percent) {
        if (amount == null || percent == null) {
            return zero();
        }
        return scale(amount.multiply(percent).divide(HUNDRED, 10, RoundingMode.HALF_UP));
    }

    /** {@code part / whole × 100}; returns 0 when whole is 0. */
    public static BigDecimal asPercent(BigDecimal part, BigDecimal whole) {
        if (whole == null || whole.signum() == 0) {
            return zero();
        }
        return part.multiply(HUNDRED).divide(whole, SCALE, RoundingMode.HALF_UP);
    }

    public static BigDecimal qty(BigDecimal value) {
        return (value == null ? BigDecimal.ZERO : value).setScale(QTY_SCALE, RoundingMode.HALF_UP);
    }
}
