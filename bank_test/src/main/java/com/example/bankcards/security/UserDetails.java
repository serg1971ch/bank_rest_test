package com.example.bankcards.security;


import org.springframework.security.core.GrantedAuthority;

import java.util.Collection;


public interface UserDetails extends org.springframework.security.core.userdetails.UserDetails {
    Long getId();
}
