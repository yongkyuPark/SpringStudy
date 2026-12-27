package org.example.devproject.todo.controller;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;

@Controller // 이 클래스는 Spring MVC의 컨트롤러로 동작함을 나타냄
public class HomeController {

    @GetMapping("/")
    public String home() {
        return "index"; // "index"라는 이름의 뷰(템플릿)를 반환
    }

    @GetMapping("/login")
    public String login() {
        return "login";
    }

    @GetMapping("/logout")
    public String logout() {
        return "redirect:/login?logout"; // 로그아웃 후 "/login?logout" 경로로 리다이렉트
    }

}
