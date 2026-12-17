package com.example.wuaiagent.common;

/**
 * Error codes for business exceptions
 */
public enum ErrorCode {

    // 4xx - client errors
    PARAMS_ERROR(400, "Parameter error"),
    NOT_LOGIN_ERROR(401, "Not logged in"),
    NO_AUTH_ERROR(403, "No permission"),
    NOT_FOUND_ERROR(404, "Resource not found"),

    // 5xx - server errors
    SYSTEM_ERROR(500, "System error"),
    OPERATION_ERROR(500, "Operation failed");

    private final int code;
    private final String message;

    ErrorCode(int code, String message) {
        this.code = code;
        this.message = message;
    }

    public int getCode() {
        return code;
    }

    public String getMessage() {
        return message;
    }
}
