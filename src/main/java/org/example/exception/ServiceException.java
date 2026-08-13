package org.example.exception;

/**
 * Unchecked exception thống nhất cho tầng service/dao.
 * Cho phép controller bắt lỗi và hiển thị thông báo thân thiện,
 * tránh việc nuốt lỗi bằng printStackTrace() rải rác.
 */
public class ServiceException extends RuntimeException {
    public ServiceException(String message) {
        super(message);
    }

    public ServiceException(String message, Throwable cause) {
        super(message, cause);
    }
}