package com.jhw.potd.service;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

import java.util.Optional;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import com.jhw.potd.domain.Follow;
import com.jhw.potd.domain.User;
import com.jhw.potd.domain.UserRole;
import com.jhw.potd.global.dto.CustomException;
import com.jhw.potd.repository.FollowRepository;
import com.jhw.potd.repository.UserRepository;

@ExtendWith(MockitoExtension.class)
public class FollowServiceTest {

	@InjectMocks
	FollowService followService;
	@Mock
	UserRepository userRepository;
	@Mock
	FollowRepository followRepository;

	private User me;
	private User target;

	@BeforeEach
	void setUp() {
		me = new User(1L, "me@email.com", "pwd", "me", UserRole.USER);
		target = new User(2L, "target@email.com", "pwd", "target", UserRole.USER);
	}

	// === Follow ===

	@Test
	@DisplayName("팔로우 성공")
	void follow_success() {
		when(userRepository.findById(me.getId())).thenReturn(Optional.of(me));
		when(userRepository.findById(target.getId())).thenReturn(Optional.of(target));
		when(followRepository.existsByFollowerAndFollowing(me, target)).thenReturn(false);

		followService.follow(me.getId(), target.getId());

		verify(followRepository, times(1)).save(any(Follow.class));
	}

	@Test
	@DisplayName("자기 자신을 팔로우 할 수 없음")
	void follow_self_fail() {
		assertThrows(IllegalArgumentException.class,
			() -> followService.follow(me.getId(), me.getId()));
		verify(followRepository, never()).save(any());
	}

	@Test
	@DisplayName("존재하지 않는 유저가 팔로우 시도 실패")
	void follow_meNotFound_fail() {
		when(userRepository.findById(me.getId())).thenReturn(Optional.empty());

		assertThrows(CustomException.class,
			() -> followService.follow(me.getId(), target.getId()));
		verify(followRepository, never()).save(any());
	}

	@Test
	@DisplayName("존재하지 않는 대상 팔로우 실패")
	void follow_targetNotFound_fail() {
		when(userRepository.findById(me.getId())).thenReturn(Optional.of(me));
		when(userRepository.findById(target.getId())).thenReturn(Optional.empty());

		assertThrows(CustomException.class,
			() -> followService.follow(me.getId(), target.getId()));
		verify(followRepository, never()).save(any());
	}

	@Test
	@DisplayName("이미 팔로우 상태인 경우 재팔로우 실패")
	void follow_alreadyFollowing_fail() {
		when(userRepository.findById(me.getId())).thenReturn(Optional.of(me));
		when(userRepository.findById(target.getId())).thenReturn(Optional.of(target));
		when(followRepository.existsByFollowerAndFollowing(me, target)).thenReturn(true);

		assertThrows(IllegalArgumentException.class,
			() -> followService.follow(me.getId(), target.getId()));
		verify(followRepository, never()).save(any());
	}

	// === Unfollow ===

	@Test
	@DisplayName("언팔로우 성공")
	void unfollow_success() {
		when(userRepository.findById(me.getId())).thenReturn(Optional.of(me));
		when(userRepository.findById(target.getId())).thenReturn(Optional.of(target));
		when(followRepository.existsByFollowerAndFollowing(me, target)).thenReturn(true);

		followService.unfollow(me.getId(), target.getId());

		verify(followRepository, times(1)).deleteByFollowerAndFollowing(me, target);
	}

	@Test
	@DisplayName("존재하지 않는 유저가 언팔로우 시도 실패")
	void unfollow_meNotFound_fail() {
		when(userRepository.findById(me.getId())).thenReturn(Optional.empty());

		assertThrows(CustomException.class,
			() -> followService.unfollow(me.getId(), target.getId()));
		verify(followRepository, never()).deleteByFollowerAndFollowing(any(), any());
	}

	@Test
	@DisplayName("존재하지 않는 대상 언팔로우 실패")
	void unfollow_targetNotFound_fail() {
		when(userRepository.findById(me.getId())).thenReturn(Optional.of(me));
		when(userRepository.findById(target.getId())).thenReturn(Optional.empty());

		assertThrows(CustomException.class,
			() -> followService.unfollow(me.getId(), target.getId()));
		verify(followRepository, never()).deleteByFollowerAndFollowing(any(), any());
	}

	@Test
	@DisplayName("팔로우 상태가 아닌데 언팔로우 시도 실패")
	void unfollow_notFollowing_fail() {
		when(userRepository.findById(me.getId())).thenReturn(Optional.of(me));
		when(userRepository.findById(target.getId())).thenReturn(Optional.of(target));
		when(followRepository.existsByFollowerAndFollowing(me, target)).thenReturn(false);

		assertThrows(IllegalArgumentException.class,
			() -> followService.unfollow(me.getId(), target.getId()));
		verify(followRepository, never()).deleteByFollowerAndFollowing(any(), any());
	}
}