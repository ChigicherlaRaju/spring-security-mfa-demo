package com.raju.learning.service;

import lombok.RequiredArgsConstructor;

import org.springframework.security.core.authority.AuthorityUtils;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

import com.raju.learning.model.AppUser;
import com.raju.learning.repository.AppUserRepository;

@Service
@RequiredArgsConstructor
public class AppUserDetailsService implements UserDetailsService {

  private final AppUserRepository userRepository;

  @Override
  public UserDetails loadUserByUsername(String username) throws UsernameNotFoundException {
    AppUser appUser = userRepository.findByUsername(username)
        .orElseThrow(() -> new UsernameNotFoundException("User not found: " + username));

    return User.withUsername(appUser.getUsername())
        .password(appUser.getPassword())
        .authorities(AuthorityUtils.commaSeparatedStringToAuthorityList(appUser.getAuthorities()))
        .disabled(!appUser.isEnabled())
        .build();
  }

}
