package com.apple.shop;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.Optional;

@Service
@RequiredArgsConstructor
public class EditService {

    private final ItemRepository itemRepository;
    public void editItem(Long id, String title, Integer price) throws Exception{

        if(title.length() >= 100){
            throw new Exception("제목의 길이는 100자 이내여야 합니다.");
        }

        if(price < 0){
            throw new Exception("가격은 0이상의 값이여야 합니다.");
        }

        try {
            Optional<Item> result = itemRepository.findById(id); // DB의 id의 행 꺼내기
            Item item = result.get();
            item.setId(id);
            item.setTitle(title);
            item.setPrice(price);
            itemRepository.save(item);
        }catch (Exception e){
            throw new Exception("수정 중 오류 발생했습니다.");
        }
    }
}
