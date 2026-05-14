package com.apple.shop.member;

import com.apple.shop.member.Member;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface LoginRepository extends JpaRepository<Member, Long> {

    // JPA 함수 만들어달라고 소원 비는 곳
    Optional<Member> findByUsername(String username);
}
