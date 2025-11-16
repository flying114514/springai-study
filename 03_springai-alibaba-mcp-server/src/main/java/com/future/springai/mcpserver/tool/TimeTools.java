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
 * MCP（Model Context Protocol）服务提供的时间工具类
 * <p>
 * 这个类通过Spring AI的@Tool注解暴露为MCP工具，可以被AI模型调用
 * 提供了时间相关的功能，包括获取当前时间和指定时区的时间
 * <p>
 * 功能特点：
 * - 通过MCP协议提供标准化工具接口
 * - 支持时区感知的时间查询
 * - 提供格式化的时间输出
 *
 * @author Your Name
 * @version 1.0
 * @see org.springframework.ai.tool.annotation.Tool
 * @see org.springframework.ai.tool.annotation.ToolParam
 */
@Slf4j
@Component
public class TimeTools {

    /**
     * 通过时区ID获取指定时区的当前时间
     * <p>
     * 这个方法允许AI模型查询世界上任何时区的当前时间，返回格式化的时间字符串
     * <p>
     * 使用示例：
     * - 时区ID: "Asia/Shanghai" (中国上海)
     * - 时区ID: "America/New_York" (美国纽约)
     * - 时区ID: "Europe/London" (英国伦敦)
     *
     * @param zoneId 时区ID字符串，遵循IANA时区数据库格式
     *               支持的格式示例：
     *               - "Asia/Shanghai" (亚洲/上海)
     *               - "America/New_York" (美洲/纽约)
     *               - "Europe/London" (欧洲/伦敦)
     *               - "UTC" (协调世界时)
     * @return 格式化的时间字符串，格式："yyyy-MM-dd HH:mm:ss z"
     * 示例："2024-01-15 14:30:25 CST"
     * @see ZoneId
     * @see ZonedDateTime
     * @see DateTimeFormatter
     */
    @Tool(description = "通过时区id获取当前时间")
    public String getTimeByZoneId(@ToolParam(description = "时区id,比如Asis/Shanghai") String zoneId) {
        log.info(" -> mcp server 查询时区");
        ZoneId zid = ZoneId.of(zoneId);
        ZonedDateTime zonedDateTime = ZonedDateTime.now(zid);
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss z");
        return zonedDateTime.format(formatter);
    }


    /**
     * 获取系统默认时区的当前时间
     * <p>
     * 这个方法返回系统默认时区的当前时间，使用标准的ISO-8601格式
     * 格式为：YYYY-MM-DDTHH:mm:ss.sss
     * <p>
     * 适用场景：
     * - 快速获取本地时间
     * - 需要标准时间格式的场景
     * - 时间比较和计算
     *
     * @return ISO-8601格式的当前时间字符串
     * 示例："2024-01-15T14:30:25.123"
     * @see LocalDateTime
     * @see LocalDateTime#now()
     */
    @Tool(description = "获取系统默认时区的当前时间（ISO-8601格式）")
    public String getCurrentTime() {
        log.info("MCP服务器接收到当前时间查询请求");

        // 获取系统默认时区的当前时间
        LocalDateTime currentTime = LocalDateTime.now();
        String isoTime = currentTime.toString();

        log.debug("当前时间查询完成: {}", isoTime);
        return isoTime;
    }

}
