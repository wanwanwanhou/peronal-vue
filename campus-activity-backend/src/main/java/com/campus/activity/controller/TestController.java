package com.campus.activity.controller;

import com.campus.activity.common.Result;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.Map;

@RestController
@RequestMapping("/api")
public class TestController {

    @GetMapping("/hello")
    public Result<Map<String, Object>> hello() {
        Map<String, Object> info = new HashMap<>();
        info.put("message", "校园活动系统后端连接成功~");
        info.put("time", LocalDateTime.now().toString());
        return Result.success(info);
    }
}
