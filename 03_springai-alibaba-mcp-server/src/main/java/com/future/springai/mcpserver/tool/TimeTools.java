package com.future.springai.mcpserver.tool;

import lombok.extern.slf4j.Slf4j;
import org.springframework.ai.tool.annotation.Tool;
import org.springframework.ai.tool.annotation.ToolParam;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;
import java.time.ZoneId;
import java.time.ZonedDateTime;
import java.time.format.DateTimeFormatter;

/**
 * mcp 服务提供的 mcp工具
 */
@Slf4j
@Component
public class TimeTools {

    @Tool(description = "通过时区id获取当前时间")
    public String getTimeByZoneId(@ToolParam(description = "时区id,比如Asis/Shanghai") String zoneId) {
        log.info(" -> mcp server 查询时区");
        ZoneId zid = ZoneId.of(zoneId);
        ZonedDateTime zonedDateTime = ZonedDateTime.now(zid);
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss z");
        return zonedDateTime.format(formatter);
    }


    @Tool(description = "获取当前时间")
    public String getCurrentTime() {
        log.info(" -> mcp server 查询时间");
        return LocalDateTime.now().toString();
    }
}
