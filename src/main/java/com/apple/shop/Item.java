package com.apple.shop;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import lombok.ToString;

import java.util.Date;

@Entity
@ToString
@Getter @Setter
@Table(indexes = @Index(columnList = "title", name="작명"))
public class Item {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String title;
    private Integer price;

    public void 아이디(Long id){
        this.id = id;
    }

    public void 제목(String title){
        this.title = title;
    }

    public void 가격(Integer price){
        this.price = price;
    }
}


@Entity
@ToString
class Notice{
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    public Long id;
    public String title;
    public Date date;
}

