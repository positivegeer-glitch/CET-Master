package com.cet.exception;

import com.cet.dto.ApiResponse;
import jakarta.validation.ConstraintViolationException;
import lombok.extern.slf4j.Slf4j;
import org.apache.catalina.connector.ClientAbortException;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.validation.BindException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.io.IOException;

@Slf4j
@RestControllerAdvice
public class GlobalExceptionHandler {

    @ExceptionHandler(BizException.class)
    public ApiResponse<Void> handleBiz(BizException e) {
        return ApiResponse.error(e.getCode(), e.getMessage());
    }

    @ExceptionHandler({MethodArgumentNotValidException.class, BindException.class, ConstraintViolationException.class})
    public ApiResponse<Void> handleValidation(Exception e) {
        return ApiResponse.error(400, "Validation error: " + e.getMessage());
    }

    @ExceptionHandler(HttpMessageNotReadableException.class)
    public ApiResponse<Void> handleNotReadable(HttpMessageNotReadableException e) {
        return ApiResponse.error(400, "Bad request: " + e.getMessage());
    }

    /**
     * 浏览器中断音频/文件流连接时，不再当成系统异常处理。
     * 否则会在 audio/mpeg 响应里错误地尝试返回 ApiResponse，触发二次异常。
     */
    @ExceptionHandler(ClientAbortException.class)
    public void handleClientAbort(ClientAbortException e) {
        log.warn("Client aborted connection: {}", e.getMessage());
    }

    /**
     * 某些中断不会包装成 ClientAbortException，而是普通 IOException。
     */
    @ExceptionHandler(IOException.class)
    public void handleIo(IOException e) throws IOException {
        String msg = e.getMessage();
        if (msg != null) {
            String lower = msg.toLowerCase();
            if (lower.contains("broken pipe") || lower.contains("connection reset by peer")) {
                log.warn("Client disconnected: {}", msg);
                return;
            }
        }
        throw e;
    }

    @ExceptionHandler(Exception.class)
    public ApiResponse<Void> handleOther(Exception e) {
        log.error("Unhandled error", e);
        return ApiResponse.error(500, "Internal server error");
    }
}