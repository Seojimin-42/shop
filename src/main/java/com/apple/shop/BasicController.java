package com.apple.shop;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ResponseBody;

import java.time.LocalDateTime;
import java.time.ZonedDateTime;
import java.util.Date;

@Controller
public class BasicController {
    @GetMapping("/")
    String hello(){
        return "index.html";
    }

    @GetMapping("/URL")
    @ResponseBody // 문자 그대로 보내달라는 의미
    String about(){
        return "URL 사이트입니다.";
    }

    @GetMapping("/mypage")
    @ResponseBody
    String mypage(){
        return "내 페이지";
    }

    @GetMapping("/date")
    @ResponseBody
    String date(){
        return LocalDateTime.now().toString();
    }

}
