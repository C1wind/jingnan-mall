package com.jingnan.common;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

/**
 * 模板中使用的格式化工具，通过 ${@fmt.xxx(...)} 调用。
 */
public class Fmt {

    private static final DateTimeFormatter DATE_TIME = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm");

    public String dt(LocalDateTime value) {
        return value == null ? "—" : DATE_TIME.format(value);
    }
}
