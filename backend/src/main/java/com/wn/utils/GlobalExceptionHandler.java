package com.wn.utils;

import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.ResponseBody;

import java.sql.SQLException;

/**
 * 全局异常处理类
 */
@ControllerAdvice
public class GlobalExceptionHandler {

    @ExceptionHandler(Exception.class)
    @ResponseBody
    public ResponseEntity exceptionHandler(Exception ex) {
        ex.printStackTrace();
        return ResponseEntity.error().msg("系统内部错误");
    }

    @ExceptionHandler(NullPointerException.class)
    @ResponseBody
    public ResponseEntity handlerException(NullPointerException exception) {
        return ResponseEntity.error().msg("空指针异常");
    }

    @ExceptionHandler(IllegalArgumentException.class)
    @ResponseBody
    public ResponseEntity handleIllegalArgumentException(IllegalArgumentException ex) {
        return ResponseEntity.error().msg(ex.getMessage());
    }

    @ExceptionHandler(MethodArgumentNotValidException.class)
    @ResponseBody
    public ResponseEntity handleValidationException(MethodArgumentNotValidException ex) {
        String message = ex.getBindingResult().getFieldErrors().stream()
                .findFirst()
                .map(error -> error.getDefaultMessage())
                .orElse("参数验证失败");
        return ResponseEntity.error().msg(message);
    }

    @ExceptionHandler(SQLException.class)
    @ResponseBody
    public ResponseEntity handleSQLException(SQLException ex) {
        return ResponseEntity.error().msg("数据库操作失败");
    }
}
