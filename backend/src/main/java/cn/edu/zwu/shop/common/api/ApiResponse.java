package cn.edu.zwu.shop.common.api;

import java.util.Collections;

public class ApiResponse<T> {

    private final int errno;
    private final String errmsg;
    private final T data;

    private ApiResponse(int errno, String errmsg, T data) {
        this.errno = errno;
        this.errmsg = errmsg;
        this.data = data;
    }

    public static <T> ApiResponse<T> success(T data) {
        return new ApiResponse<>(0, "", data);
    }

    public static <T> ApiResponse<T> success(T data, String errmsg) {
        return new ApiResponse<>(0, errmsg, data);
    }

    @SuppressWarnings("unchecked")
    public static ApiResponse<Object> successEmpty(String errmsg) {
        return new ApiResponse<>(0, errmsg, Collections.emptyMap());
    }

    public static <T> ApiResponse<T> fail(int errno, String errmsg) {
        return new ApiResponse<>(errno, errmsg, null);
    }

    public static <T> ApiResponse<T> fail(String errmsg) {
        return fail(1000, errmsg);
    }

    public int getErrno() {
        return errno;
    }

    public String getErrmsg() {
        return errmsg;
    }

    public T getData() {
        return data;
    }
}
