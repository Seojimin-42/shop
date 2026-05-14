package com.apple.shop;

//import homework.NoticeRepository;
import com.apple.shop.comment.CommentRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.http.ResponseEntity;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import java.util.*;


@Controller
@RequiredArgsConstructor
public class ItemController {

    private final ItemRepository itemRepository;
    private final ItemService itemService;
    private final EditService editService;
    private final S3Service s3Service;
    private final CommentRepository commentRepository;
    private Long id;

    @GetMapping("/list")
    List<Item> list(Model model) {
        List<Item> result = itemRepository.findAll();
        model.addAttribute("items", result);
        var a = new Item();
        System.out.println(a.toString());

        return result;
    }

    private final NoticeRepository noticeRepository;

    @GetMapping("/notice")
    List<Notice> listNotice(Model model) {
        List<Notice> result = noticeRepository.findAll();
        model.addAttribute("notices", result);
        var a = new Item();
        System.out.println(a.toString());

        return result;

    }

    @GetMapping("/write")
    String write() {
        return "write.html";
    }


    @PostMapping("/add")
    String addPost(String title, Integer price) {

        itemService.saveItem(title, price);
        return "redirect:/list";
    }


    @GetMapping("/detail/{id}")
    String detail(@PathVariable Long id, Model model) {

        var comments = commentRepository.findAllByParentId(id);
//        System.out.println("comments" + comments); // 디버깅용 출력

        Optional<Item> result = itemRepository.findById(id); // DB의 id의 행 꺼내기

        if (result.isPresent()) {
            model.addAttribute("item", result.get()); // 아이템 데이터 모델에 추가
            model.addAttribute("comments", comments); // 댓글 데이터를 모델에 추가
            return "detail.html";
        } else {
            return "redirect:/list";
        }
    }

    @GetMapping("/edit/{id}")
    String edit(@PathVariable Long id, Model model) {
        Optional<Item> result = itemRepository.findById(id); // DB의 id의 행 꺼내기
        if (result.isPresent()) {
            model.addAttribute("item", result.get());
            return "edit.html";
        } else {
            return "redirect:/list";
        }
    }

    @PostMapping("/editnow/{id}")
    String editPost(String title, Integer price, Model model, @PathVariable Long id) throws Exception {
        Optional<Item> result = itemRepository.findById(id); // DB의 id의 행 꺼내기
        if (result.isPresent()) {
            editService.editItem(id, title, price);
            return "redirect:/list";
        } else {
            return "DB데이터 없음.";
        }
    }

    @DeleteMapping("/delete")
    ResponseEntity<String> deleteItem(@RequestParam Long id) {
        itemRepository.deleteById(id);
        return ResponseEntity.status(200).body("삭제완료");
    }

    @GetMapping("/hasing")
    String hasing(@RequestParam String pw) {
        var result = new BCryptPasswordEncoder().encode(pw);
        System.out.println(result);
        return "redirect:/list";
    }

    @GetMapping("/list/page/{abc}")
    String getListPage(Model model, @PathVariable Integer abc) {

        Page<Item> result = itemRepository.findPageBy(PageRequest.of(abc-1,5)); // PageRequest.of("n번째 페이지", "페이지 당 n개")
        model.addAttribute("items", result);

        System.out.println(result.getTotalPages());
        System.out.println(result.hasNext());

        return "list.html";
    }

    @GetMapping("/presigned-url")
    @ResponseBody
    String getURL(@RequestParam String filename){
        System.out.println(filename);
        var result = s3Service.createPresignedUrl("test/" + filename);
        System.out.println(result);
        return result;
    }

    @GetMapping("/search")
    String postSearch(@RequestParam String searchText, Model model){
        List<Item> result = itemRepository.rawQuery1(searchText);

        if(!result.isEmpty()) {
            Long id = result.get(0).getId();
            return "redirect:/detail/" + id;
        }
        else{
            model.addAttribute("message", "검색 결과가 없습니다.");
            return "list.html";
        }
    }


}