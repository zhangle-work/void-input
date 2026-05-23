package com.voiceinput;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@SpringBootApplication
public class VoiceInputApplication {
    public static void main(String[] args) {
        System.out.println("---- 语音输入法（Web前后端分离版本） ----");
        SpringApplication.run(VoiceInputApplication.class, args);
        System.out.println("后端服务已启动！请在浏览器访问 http://localhost:8080");
    }
}
