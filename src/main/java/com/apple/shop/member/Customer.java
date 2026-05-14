package com.apple.shop.member;

import lombok.Getter;
import lombok.Setter;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.userdetails.User;

import java.util.Collection;

@Getter
@Setter
public class Customer extends User {
    public static String displayName;
    public Long id;

    public Customer(
            String username,
            String password,
            Collection<? extends GrantedAuthority> authorities)
    {
        super(username, password, authorities);
    }
}
