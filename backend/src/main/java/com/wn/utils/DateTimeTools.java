package com.wn.utils;

import org.springframework.ai.tool.annotation.Tool;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.i18n.LocaleContextHolder;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;


@Component
public class DateTimeTools {
    @Value("${server.port}")
    int port;

    @Tool(description = "获取当前地区的系统时间")
    String getCurrentDateTime() {
        System.out.println("获取yml的端口"+port);
        return LocalDateTime.now().atZone(LocaleContextHolder.getTimeZone().toZoneId()).toString();
    }

}
