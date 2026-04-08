package com.scots.service;

import com.scots.dto.request.LoginRequest;
import com.scots.dto.response.LoginResponse;
import com.scots.entity.User;
import com.scots.enums.Role;
import com.scots.repository.UserRepository;
import com.scots.util.JwtUtil;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;

import java.util.Optional;

import static org.assertj.core.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class AuthServiceTest {

    @Mock private AuthenticationManager authenticationManager;
    @Mock private UserRepository userRepository;
    @Mock private JwtUtil jwtUtil;

    @InjectMocks
    private AuthService authService;

    private User testUser;

    @BeforeEach
    void setUp() {
        testUser = User.builder()
                .id(1L)
                .username("student1")
                .fullName("Test Student")
                .role(Role.STUDENT)
                .build();
    }

    @Test
    @DisplayName("Successful login returns token and user details")
    void successfulLogin() {
        LoginRequest request = new LoginRequest("student1", "password123");
        Authentication auth = mock(Authentication.class);

        when(authenticationManager.authenticate(any(UsernamePasswordAuthenticationToken.class)))
                .thenReturn(auth);
        when(userRepository.findByUsername("student1")).thenReturn(Optional.of(testUser));
        when(jwtUtil.generateToken("student1", "STUDENT")).thenReturn("test-jwt-token");

        LoginResponse response = authService.login(request);

        assertThat(response).isNotNull();
        assertThat(response.token()).isEqualTo("test-jwt-token");
        assertThat(response.username()).isEqualTo("student1");
        assertThat(response.fullName()).isEqualTo("Test Student");
        assertThat(response.role()).isEqualTo("STUDENT");
        assertThat(response.userId()).isEqualTo(1L);

        verify(authenticationManager).authenticate(any(UsernamePasswordAuthenticationToken.class));
        verify(userRepository).findByUsername("student1");
        verify(jwtUtil).generateToken("student1", "STUDENT");
    }

    @Test
    @DisplayName("Login with invalid credentials throws exception")
    void invalidCredentialsThrows() {
        LoginRequest request = new LoginRequest("student1", "wrongpassword");

        when(authenticationManager.authenticate(any(UsernamePasswordAuthenticationToken.class)))
                .thenThrow(new BadCredentialsException("Bad credentials"));

        assertThatThrownBy(() -> authService.login(request))
                .isInstanceOf(BadCredentialsException.class);
    }

    @Test
    @DisplayName("Login when user not found throws RuntimeException")
    void userNotFoundThrows() {
        LoginRequest request = new LoginRequest("nonexistent", "password123");
        Authentication auth = mock(Authentication.class);

        when(authenticationManager.authenticate(any(UsernamePasswordAuthenticationToken.class)))
                .thenReturn(auth);
        when(userRepository.findByUsername("nonexistent")).thenReturn(Optional.empty());

        assertThatThrownBy(() -> authService.login(request))
                .isInstanceOf(RuntimeException.class)
                .hasMessageContaining("User not found");
    }

    @Test
    @DisplayName("Login for Principal returns correct role")
    void principalLoginReturnsCorrectRole() {
        User principal = User.builder()
                .id(10L).username("principal1").fullName("Test Principal")
                .role(Role.PRINCIPAL).build();

        LoginRequest request = new LoginRequest("principal1", "admin123");
        Authentication auth = mock(Authentication.class);

        when(authenticationManager.authenticate(any())).thenReturn(auth);
        when(userRepository.findByUsername("principal1")).thenReturn(Optional.of(principal));
        when(jwtUtil.generateToken("principal1", "PRINCIPAL")).thenReturn("principal-token");

        LoginResponse response = authService.login(request);

        assertThat(response.role()).isEqualTo("PRINCIPAL");
        assertThat(response.userId()).isEqualTo(10L);
    }

    @Test
    @DisplayName("Login for Placement Officer returns correct role")
    void placementOfficerLoginReturnsCorrectRole() {
        User po = User.builder()
                .id(20L).username("po1").fullName("Test PO")
                .role(Role.PLACEMENT_OFFICER).build();

        LoginRequest request = new LoginRequest("po1", "pass");
        Authentication auth = mock(Authentication.class);

        when(authenticationManager.authenticate(any())).thenReturn(auth);
        when(userRepository.findByUsername("po1")).thenReturn(Optional.of(po));
        when(jwtUtil.generateToken("po1", "PLACEMENT_OFFICER")).thenReturn("po-token");

        LoginResponse response = authService.login(request);

        assertThat(response.role()).isEqualTo("PLACEMENT_OFFICER");
        assertThat(response.token()).isEqualTo("po-token");
    }
}
