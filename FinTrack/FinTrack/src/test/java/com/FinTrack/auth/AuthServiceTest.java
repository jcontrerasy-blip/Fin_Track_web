package com.FinTrack.auth;

import com.FinTrack.auth.dto.RegisterRequestDTO;
import com.FinTrack.exception.BusinessException;
import com.FinTrack.security.JwtService;
import com.FinTrack.user.User;
import com.FinTrack.user.UserRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.util.Optional;

import static org.assertj.core.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class AuthServiceTest {

    @Mock private UserRepository      userRepository;
    @Mock private PasswordEncoder     passwordEncoder;
    @Mock private JwtService          jwtService;
    @Mock private AuthenticationManager authenticationManager;

    @InjectMocks private AuthService authService;

    @Test
    void register_retornaToken_cuandoEmailNoExiste() {
        RegisterRequestDTO dto = new RegisterRequestDTO();
        dto.setFullName("Juan Perez");
        dto.setEmail("juan@test.com");
        dto.setPassword("Password1!");

        when(userRepository.existsByEmail(any())).thenReturn(false);
        when(passwordEncoder.encode(any())).thenReturn("encodedPass");
        when(userRepository.save(any())).thenReturn(
                User.builder().id(1L).email("juan@test.com")
                        .fullName("Juan Perez").password("encodedPass").build());
        when(jwtService.generateToken(any())).thenReturn("jwt-token");

        var response = authService.register(dto);

        assertThat(response.getToken()).isEqualTo("jwt-token");
        assertThat(response.getEmail()).isEqualTo("juan@test.com");
    }

    @Test
    void register_lanzaExcepcion_cuandoEmailYaExiste() {
        RegisterRequestDTO dto = new RegisterRequestDTO();
        dto.setEmail("existente@test.com");
        dto.setPassword("Password1!");
        dto.setFullName("Test");

        when(userRepository.existsByEmail(any())).thenReturn(true);

        assertThatThrownBy(() -> authService.register(dto))
                .isInstanceOf(BusinessException.class)
                .hasMessageContaining("Ya existe una cuenta");
    }
}