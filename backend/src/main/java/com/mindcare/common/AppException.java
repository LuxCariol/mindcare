package com.mindcare.common;

import lombok.Getter;

@Getter
public class AppException extends RuntimeException {
    private final int code;

    public AppException(AppStatusCode statusCode) {
        super(statusCode.getMsg());
        this.code = statusCode.getCode();
    }

    public AppException(int code, String msg) {
        super(msg);
        this.code = code;
    }
}
