package com.apple.shop.comment;

import com.apple.shop.member.Customer;
import lombok.RequiredArgsConstructor;

import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;

@Controller // 웹 요청을 처리하는 클래스에서 사용.
@RequiredArgsConstructor // 레포지토리 등록하기 위해 사용

public class CommentController {

    private final CommentRepository commentRepository;

    @PostMapping("/comment")
    String postComment(@RequestParam String content,
                       @RequestParam Long parent,
                       Authentication auth) {

        Customer user = (Customer) auth.getPrincipal();

        var data = new Comment();
        data.setContent(content);
        data.setUsername(user.getUsername());
        data.setParentId(parent);
        commentRepository.save(data);
        return "redirect:/list";
    }


}
