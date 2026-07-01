package cn.edu.zwu.shop.common.exception;

public class BusinessException extends RuntimeException {

    private final int errno;

    public BusinessException(int errno, String message) {
        super(message);
        this.errno = errno;
    }

    public BusinessException(String message) {
        this(1000, message);
    }

    public int getErrno() {
        return errno;
    }
}
