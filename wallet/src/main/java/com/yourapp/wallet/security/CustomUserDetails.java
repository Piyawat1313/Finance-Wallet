package com.yourapp.wallet.security;
import com.yourapp.wallet.entity.User;
import com.yourapp.wallet.repository.UserRepository;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

import java.util.Collection;
import java.util.List;


public class CustomUserDetails implements UserDetails{
    private final Long id;
    private final String username;
    private final String password;
    private final Collection<? extends GrantedAuthority> authorities;


    // รับ User Entity มาแปลงเป็น CustomUserDetals
    public CustomUserDetails(User user){
        this.id = user.getId();
        this.username = user.getUsername();
        this.password = user.getPasswordHash();

        // กำหนด Role ให้กับ Spring Security
        this.authorities = List.of(new SimpleGrantedAuthority(user.getRole()));
    }

    // สร้าง getter สำหรับดึง ID
    public Long getId(){
        return id;
    }

    @Override
    public Collection<? extends GrantedAuthority> getAuthorities() {
        return authorities;
    }

    @Override
    public String getPassword() {
        return password;
    }

    @Override
    public String getUsername() {
        return username;
    }

    // ตั้งค่าสถานะของ Account เป็น True ทั้งหมดเพื่อให้ระบบทำงานได้ปกติ
    @Override
    public boolean isAccountNonExpired() {
        return true;
    }

    @Override
    public boolean isAccountNonLocked() {
        return true;
    }

    @Override
    public boolean isCredentialsNonExpired() {
        return true;
    }

    @Override
    public boolean isEnabled() {
        return true;
    }

   
}
