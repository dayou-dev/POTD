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
import org.springframework.test.util.ReflectionTestUtils;

import com.jhw.potd.domain.Feed;
import com.jhw.potd.domain.Like;
import com.jhw.potd.domain.User;
import com.jhw.potd.domain.UserRole;
import com.jhw.potd.global.dto.CustomException;
import com.jhw.potd.repository.FeedRepository;
import com.jhw.potd.repository.LikeRepository;
import com.jhw.potd.repository.UserRepository;

@ExtendWith(MockitoExtension.class)
public class LikeServiceTest {

	@InjectMocks
	LikeService likeService;
	@Mock
	LikeRepository likeRepository;
	@Mock
	UserRepository userRepository;
	@Mock
	FeedRepository feedRepository;

	private User user;
	private Feed feed;

	@BeforeEach
	void setUp() {
		user = new User(1L, "user@email.com", "pwd", "user", UserRole.USER);

		User feedOwner = new User(2L, "owner@email.com", "pwd", "owner", UserRole.USER);
		feed = Feed.builder().user(feedOwner).imgUrl("img").content("content").build();
		ReflectionTestUtils.setField(feed, "id", 10L);
	}

	@Test
	@DisplayName("좋아요 등록 성공 - 기존에 없으면 저장하고 true 반환")
	void feedLike_create_success() {
		when(userRepository.findById(user.getId())).thenReturn(Optional.of(user));
		when(feedRepository.findById(feed.getId())).thenReturn(Optional.of(feed));
		when(likeRepository.existsByUserAndFeed(user, feed)).thenReturn(false);

		boolean result = likeService.feedLike(user.getId(), feed.getId());

		assertTrue(result);
		verify(likeRepository, times(1)).save(any(Like.class));
		verify(likeRepository, never()).deleteByUserAndFeed(any(), any());
	}

	@Test
	@DisplayName("좋아요 취소 성공 - 이미 있으면 삭제하고 false 반환")
	void feedLike_cancel_success() {
		when(userRepository.findById(user.getId())).thenReturn(Optional.of(user));
		when(feedRepository.findById(feed.getId())).thenReturn(Optional.of(feed));
		when(likeRepository.existsByUserAndFeed(user, feed)).thenReturn(true);

		boolean result = likeService.feedLike(user.getId(), feed.getId());

		assertFalse(result);
		verify(likeRepository, times(1)).deleteByUserAndFeed(user, feed);
		verify(likeRepository, never()).save(any());
	}

	@Test
	@DisplayName("존재하지 않는 유저로 좋아요 실패")
	void feedLike_userNotFound_fail() {
		when(userRepository.findById(user.getId())).thenReturn(Optional.empty());

		assertThrows(CustomException.class,
			() -> likeService.feedLike(user.getId(), feed.getId()));
		verify(likeRepository, never()).save(any());
		verify(likeRepository, never()).deleteByUserAndFeed(any(), any());
	}

	@Test
	@DisplayName("존재하지 않는 피드에 좋아요 실패")
	void feedLike_feedNotFound_fail() {
		when(userRepository.findById(user.getId())).thenReturn(Optional.of(user));
		when(feedRepository.findById(999L)).thenReturn(Optional.empty());

		assertThrows(CustomException.class,
			() -> likeService.feedLike(user.getId(), 999L));
		verify(likeRepository, never()).save(any());
		verify(likeRepository, never()).deleteByUserAndFeed(any(), any());
	}
}