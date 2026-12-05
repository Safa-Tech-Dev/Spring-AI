package com.spring.ollama.tools;

import com.spring.ollama.service.ChatServiceImpl;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.ai.tool.annotation.Tool;
import org.springframework.ai.tool.annotation.ToolParam;
import org.springframework.context.i18n.LocaleContextHolder;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

public class SimpleDateTimeTool {

    private Logger logger = LoggerFactory.getLogger(SimpleDateTimeTool.class);

    @Tool(description = "Get current Date and Time in users zone.")
    public String getCurrentDateTime(){

        logger.info("Tools Calling...");
        logger.info("Get current Date and Time in users zone.");
        logger.info("========== TOOL CALLED ==========");
        String dateTime = LocalDateTime.now()
                .atZone(LocaleContextHolder.getTimeZone().toZoneId())
                .toString();
        logger.info("Tool result: {}", dateTime);
        return dateTime;
    }

    @Tool(description = "Set the Alarm for given time.")
    public void setAlarm(@ToolParam(description = "Time in ISO-8601 format") String time){


        LocalDateTime localDateTime = LocalDateTime.parse(time, DateTimeFormatter.ISO_DATE_TIME);
        logger.info("Set the Alarm for given time. {} ", time);

    }
}
