package com.yourapp.wallet.service;

import com.yourapp.wallet.entity.User;
import com.yourapp.wallet.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.userdetails.UserDetails;
import com.yourapp.wallet.security.CustomUserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

@Service
public class CustomUserDetailsService implements UserDetailsService{
    
    @Autowired
    private UserRepository userRepository;

    @Override
     public UserDetails loadUserByUsername(String username) throws UsernameNotFoundException{
        
        // ค้นหา User จากฐานข้อมูลด้วย username
        User user = userRepository.findByUsername(username)
            .orElseThrow(() -> new UsernameNotFoundException("ไม่พบผู้ใช้งานชื่อ: " + username));
        
        return new CustomUserDetails(user);
    }
}
