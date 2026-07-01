package cn.edu.zwu.shop.common.util;

import java.math.BigDecimal;
import java.util.List;

public final class RequestValueNormalizer {

    private RequestValueNormalizer() {
    }

    public static String stringOrEmpty(String value) {
        return value == null ? "" : value;
    }

    public static Long longOrZero(Long value) {
        return value == null ? 0L : value;
    }

    public static Integer intOrZero(Integer value) {
        return value == null ? 0 : value;
    }

    public static BigDecimal decimalOrZero(BigDecimal value) {
        return value == null ? BigDecimal.ZERO : value;
    }

    public static <T> List<T> listOrEmpty(List<T> value) {
        return value == null ? List.of() : value;
    }
}
