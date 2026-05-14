package com.apple.shop.member;


import io.jsonwebtoken.Claims;
import jakarta.servlet.http.Cookie;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;

import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.config.annotation.authentication.builders.AuthenticationManagerBuilder;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.Map;

@Controller
@RequiredArgsConstructor
public class MemberController {

    private final LoginRepository loginRepository;
    private final PasswordEncoder passwordEncoder;
    private final AuthenticationManagerBuilder authenticationManagerBuilder;

    @GetMapping("/member")
    String member() {
        return "member.html";
    }

    @PostMapping("/member")
    String addlogin(@RequestParam String username, String password, String displayName) throws Exception {

        /* 1. 너무 짧은 아이디, 비밀번호 2. DB에 이미 존재하는 아이디 */
        if (username.length() < 8 || password.length() < 8) {
            throw new Exception("아이디 혹은 비밀번호가 8자 이상이여야 합니다.");
        }

        if (loginRepository.findByUsername(username).isPresent()) {
            throw new Exception("DB 아이디가 중복됩니다.");
        }

        Member login = new Member();
        login.setUsername(username);
        var hash = passwordEncoder.encode(password); // 암호화된 비밀번호 저장
        login.setPassword(hash);
        login.setDisplayname(displayName);
        loginRepository.save(login);

        return "redirect:/list";
    }

    @GetMapping("/login")
    public String login() {
        return "login.html";
    } // return값 다른데로 바꾸기

    @GetMapping("/my-page")
    public String mypage(Authentication auth) {
        Customer result = (Customer) auth.getPrincipal();
        System.out.println(result.displayName);
        return "mypage.html";
    }

    @GetMapping("/user/1")
    @ResponseBody
    public MemberDto getUser() {
        var a = loginRepository.findById(10L);
        var result = a.get();

        var data = new MemberDto(result.getUsername(), result.getDisplayname());
        return data;
    }

    @PostMapping("/login/jwt")
    @ResponseBody
    public String loginJWT(@RequestBody Map<String, String> data,
                           HttpServletResponse response
                          ) {

        var authToken = new UsernamePasswordAuthenticationToken(
                data.get("username"), data.get("password")
        );
        var auth = authenticationManagerBuilder.getObject().authenticate(authToken);
        SecurityContextHolder.getContext().setAuthentication(auth);

            var jwt = JwtUtil.createToken(SecurityContextHolder.getContext().getAuthentication()); // Access Token 생성

            var refreshToken = JwtUtil.createRefreshToken(data.get("username")); // Refresh Token 생성

            //System.out.println(jwt);

        // Refresh Token을 HttpOnly 쿠키로 저장
        var refreshCookie = new Cookie("refreshToken", refreshToken);
        refreshCookie.setMaxAge(7 * 24 * 60 * 60); // 7일
        refreshCookie.setHttpOnly(true);
        refreshCookie.setPath("/");
        response.addCookie(refreshCookie);

        // 응답으로 Access Token 반환
        Map<String, String> tokens = new HashMap<>();
        tokens.put("accessToken", jwt);
        tokens.put("refreshToken", refreshToken); // 필요 시 추가 반환
        return tokens.toString();
        }

    @GetMapping("/my-page/jwt")
    @ResponseBody
    String myPageJWT(Authentication auth) {

        var user = (Customer) auth.getPrincipal();
//        System.out.println(user);
//        System.out.println(user.displayName);
//        System.out.println(user.getAuthorities());
//
//        return "마이페이지데이터";

        if (auth == null) {
            System.out.println("Authentication is null in method argument");
            auth = SecurityContextHolder.getContext().getAuthentication(); // SecurityContextHolder에서 가져오기
        }

        if (auth == null || !auth.isAuthenticated()) {
            return "Authentication is missing or invalid";
        }

        return "Welcome, " + user.getUsername();
    }

    @PostMapping("/token/refresh")
    @ResponseBody
    public Map<String, String> refreshAccessToken(@CookieValue("refreshToken") String refreshToken) {

        try {
            Claims claims = JwtUtil.extractToken(refreshToken); // Refresh Token 검증
            String username = claims.getSubject();

            // 새로운 Access Token 생성
            var newAccessToken = JwtUtil.createToken(SecurityContextHolder.getContext().getAuthentication());

            Map<String, String> tokens = new HashMap<>();
            tokens.put("accessToken", newAccessToken);
            return tokens;

        } catch (Exception e) {
            throw new RuntimeException("Invalid Refresh Token");
        }
    }

}




class MemberDto {
    public String username;
    public String displayname;
    MemberDto(String a, String b) {
        this.username = a;
        this.displayname = b;
    }
}