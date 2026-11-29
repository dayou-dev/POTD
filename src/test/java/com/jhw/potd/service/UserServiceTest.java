package com.jhw.potd.service;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

import java.util.Optional;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import com.jhw.potd.controller.dto.request.LoginRequest;
import com.jhw.potd.global.SessionConstant;
import com.jhw.potd.global.dto.CustomException;
import com.jhw.potd.global.encryption.EncryptPasswordEncoder;
import com.jhw.potd.controller.dto.request.SignUpRequest;
import com.jhw.potd.domain.User;
import com.jhw.potd.repository.UserRepository;

import jakarta.servlet.http.HttpSession;

/**
 * 1. @ExtendWith(MockitoExtension.class)
 * JUnit5 테스트 클래스에서 Mockito 프레임워크를 사용하도록 연동하는 설정 어노테이션
 * 해당 설정이 있어야 @Mock, @InjectMocks 사용 가능
 * 2. @InjectMocks
 * 테스트 대상이되는 실제 객체에 사용
 * @Mock 생성한 가짜 객체들을 이 테스트 대상 객체에 자동으로 의존성 주입(DI)
 * 3. @Mock
 * 실제 동작이 되지 않는 가짜 객체 생, 테스트 대상이 의존하는 외부 객체에 사용(API client, Repository)
 *
 */
@ExtendWith(MockitoExtension.class)
public class UserServiceTest {

	@InjectMocks
	private UserService userService;
	@Mock
	private HttpSession httpSession;
	@Mock
	EncryptPasswordEncoder encoder;
	@Mock
	private UserRepository userRepository;

	@BeforeEach
	void setUser() {
		User.builder()
			.email("test@email.com")
			.password(encoder.encode("pwd123"))
			.nickname("test").build();
	}

	@Test
	@DisplayName(value = "이미 가입된 이메일이 존재해 회원가입 실패")
	void duplicate_email_signUp_fail() {
		when(userRepository.existsByEmail("test@email.com")).thenReturn(Boolean.TRUE);
		SignUpRequest signUpRequest = new SignUpRequest("test@email.com", "pwd123", "test");
		assertThrows(CustomException.class, () -> {
			userService.signUp(signUpRequest);
		});
	}

	@Test
	@DisplayName(value = "이미 가입된 닉네임이 존재해 회원가입 실패")
	void duplicate_nickname_signUp_fail() {
		when(userRepository.existsByNickname("test")).thenReturn(Boolean.TRUE);
		SignUpRequest signUpRequest = new SignUpRequest("test@email.com", "pwd123", "test");
		assertThrows(CustomException.class, () -> {
			userService.signUp(signUpRequest);
		});
	}

	@Test
	@DisplayName(value = "회원가입 성공")
	void signUp_success() {
		SignUpRequest signUpRequest = new SignUpRequest("test2@email.com", "pwd123", "test2");
		userService.signUp(signUpRequest);
		verify(userRepository, times(1)).save(any(User.class));
	}

	@Test
	@DisplayName(value = "가입되어있지 않은 이메일로 로그인 실패")
	void invalid_email_login_fail() {
		LoginRequest loginRequest = new LoginRequest("test@123.com", "pwd123");
		assertThrows(CustomException.class, () -> {
			userService.login(loginRequest);
		});
	}

	@Test
	@DisplayName(value = "비밀번호가 일치하지 않아 로그인 실패")
	void invalid_password_login_fail() {
		LoginRequest loginRequest = new LoginRequest("test@123.com", "pwd");
		when(userRepository.existsByEmail(loginRequest.getEmail())).thenReturn(true);
		when(encoder.encode(loginRequest.getPassword())).thenReturn("invalid-pwd123");
		when(userRepository.findByEmailAndPassword(loginRequest.getEmail(), "invalid-pwd123")).thenReturn(
			Optional.empty());
		assertThrows(CustomException.class, () -> {
			userService.login(loginRequest);
		});
	}

	@Test
	@DisplayName(value = "로그인 성공")
	void login_success() {
		LoginRequest loginRequest = new LoginRequest("test@123.com", "pwd123");
		User user = User.builder()
			.email("test@email.com")
			.password(("encode-pwd123"))
			.nickname("test")
			.build();

		when(userRepository.existsByEmail(loginRequest.getEmail())).thenReturn(true);
		when(encoder.encode("pwd123")).thenReturn("encode-pwd123");
		when(userRepository.findByEmailAndPassword(loginRequest.getEmail(), "encode-pwd123")).thenReturn(
			Optional.of(user));

		userService.login(loginRequest);
		verify(userRepository, atLeastOnce()).findByEmailAndPassword(loginRequest.getEmail(),
			"encode-pwd123");
		verify(httpSession).setAttribute(eq(SessionConstant.USER_ID), any());
	}
}
