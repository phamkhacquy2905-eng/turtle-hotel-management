package com.example.Hotel.security;

import com.example.Hotel.model.Staff;
import com.example.Hotel.repository.StaffRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;

@Service
public class StaffUserDetailsService implements UserDetailsService {

    @Autowired
    private StaffRepository staffRepository;

    @Override
    public UserDetails loadUserByUsername(String username) throws UsernameNotFoundException {
        // 1. Tìm nhân viên trong file staff.xlsx
        Staff staff = staffRepository.findByUsername(username);

        if (staff == null) {
            throw new UsernameNotFoundException("Không tìm thấy tài khoản: " + username);
        }
        List<GrantedAuthority> authorities = new ArrayList<>();
        authorities.add(new SimpleGrantedAuthority("ROLE_" + staff.getRole()));
        return new User(
                staff.getUsername(),
                staff.getPassword(), // Mật khẩu đã được mã hóa trong Excel
                authorities
        );
    }
}