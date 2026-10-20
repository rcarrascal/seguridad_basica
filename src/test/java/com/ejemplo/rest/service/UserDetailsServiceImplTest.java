package com.ejemplo.rest.service;

import com.ejemplo.rest.entity.AppUser;
import com.ejemplo.rest.repository.AppUserRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UsernameNotFoundException;

import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class UserDetailsServiceImplTest {

    @Mock
    private AppUserRepository userRepository;

    @InjectMocks
    private UserDetailsServiceImpl userDetailsService;

    @Test
    void loadUserByUsername_conUsuarioExistente_debeRetornarUserDetails() {
        AppUser appUser = new AppUser();
        appUser.setUsername("usuario1");
        appUser.setPassword("hash123");
        appUser.setRole("ROLE_USER");
        when(userRepository.findByUsername("usuario1")).thenReturn(Optional.of(appUser));

        UserDetails resultado = userDetailsService.loadUserByUsername("usuario1");

        assertThat(resultado.getUsername()).isEqualTo("usuario1");
        assertThat(resultado.getPassword()).isEqualTo("hash123");
        assertThat(resultado.getAuthorities())
                .anyMatch(a -> a.getAuthority().equals("ROLE_USER"));
    }

    @Test
    void loadUserByUsername_conUsuarioInexistente_debeLanzarUsernameNotFoundException() {
        when(userRepository.findByUsername("fantasma")).thenReturn(Optional.empty());

        assertThatThrownBy(() -> userDetailsService.loadUserByUsername("fantasma"))
                .isInstanceOf(UsernameNotFoundException.class)
                .hasMessageContaining("fantasma");
    }
}
