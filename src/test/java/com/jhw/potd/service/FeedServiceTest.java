package com.jhw.potd.service;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

import java.util.List;
import java.util.Optional;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.web.multipart.MultipartFile;

import com.jhw.potd.controller.dto.request.ContentRequest;
import com.jhw.potd.controller.dto.response.FeedResponse;
import com.jhw.potd.domain.Feed;
import com.jhw.potd.domain.User;
import com.jhw.potd.fixture.TestFixture;
import com.jhw.potd.global.S3ClientService;
import com.jhw.potd.global.dto.CustomException;
import com.jhw.potd.repository.FeedRepository;
import com.jhw.potd.repository.FollowRepository;
import com.jhw.potd.repository.LikeRepository;
import com.jhw.potd.repository.UserRepository;

@ExtendWith(MockitoExtension.class)
public class FeedServiceTest {

	@InjectMocks
	FeedService feedService;
	@Mock
	FeedRepository feedRepository;
	@Mock
	S3ClientService s3ClientService;
	@Mock
	UserRepository userRepository;
	@Mock
	LikeRepository likeRepository;
	@Mock
	FollowRepository followRepository;

	private User owner;
	private User otherUser;
	private Feed feed;

	@BeforeEach
	void setUp() {
		owner = TestFixture.user(1L, "owner", "encoded-pwd");
		otherUser = TestFixture.user(2L, "other", "encoded-pwd");
		feed = TestFixture.feed(10L, owner);
	}

	// === Create ===

	@Test
	@DisplayName("이미지 포함 피드 작성 성공")
	void publishFeed_withImage_success() {
		when(userRepository.findById(owner.getId())).thenReturn(Optional.of(owner));
		when(s3ClientService.improvedUploadImage(any(MultipartFile.class)))
			.thenReturn("https://example.com/uploaded.jpg");
		MultipartFile file = new MockMultipartFile(
			"file", "a.jpg", "image/jpeg", "data".getBytes());
		ContentRequest request = new ContentRequest("new content");

		feedService.publishFeed(owner.getId(), request, file);

		verify(s3ClientService, times(1)).improvedUploadImage(file);
		verify(feedRepository, times(1)).save(any(Feed.class));
	}

	@Test
	@DisplayName("존재하지 않는 유저로 피드 작성 실패")
	void publishFeed_userNotFound_fail() {
		when(userRepository.findById(owner.getId())).thenReturn(Optional.empty());
		ContentRequest request = new ContentRequest("content");

		assertThrows(CustomException.class,
			() -> feedService.publishFeed(owner.getId(), request, null));
		verify(s3ClientService, never()).improvedUploadImage(any());
		verify(feedRepository, never()).save(any());
	}

	// === Read ===

	@Test
	@DisplayName("비로그인 상태 단건 피드 조회 성공")
	void getFeed_success() {
		when(feedRepository.findById(feed.getId())).thenReturn(Optional.of(feed));

		FeedResponse response = feedService.getFeed(null, feed.getId());

		assertEquals(feed.getId(), response.getFeedId());
		assertEquals(owner.getId(), response.getUserId());
		assertEquals(owner.getNickname(), response.getNickname());
		assertEquals("content", response.getContent());
		assertFalse(response.isLike());
		assertFalse(response.isAuthorFollowing());
		verify(likeRepository, never()).existsByUserAndFeed(any(), any());
		verify(followRepository, never()).existsByFollowerAndFollowing(any(), any());
	}

	@Test
	@DisplayName("존재하지 않는 피드 조회 실패")
	void getFeed_notFound_fail() {
		when(feedRepository.findById(999L)).thenReturn(Optional.empty());

		assertThrows(CustomException.class, () -> feedService.getFeed(null, 999L));
	}

	@Test
	@DisplayName("비로그인 상태 피드 목록 페이징 조회 성공")
	void getFeeds_success() {
		Pageable pageable = PageRequest.of(0, 10);
		Page<Feed> page = new PageImpl<>(List.of(feed), pageable, 1);
		when(feedRepository.findAllByOrderByCreatedAtDesc(any(Pageable.class)))
			.thenReturn(page);

		Page<FeedResponse> result = feedService.getFeeds(null, 0, 10);

		assertEquals(1, result.getTotalElements());
		assertEquals(feed.getId(), result.getContent().getFirst().getFeedId());
	}

	// === Delete ===

	@Test
	@DisplayName("본인 작성 피드 삭제 성공")
	void deleteFeed_success() {
		when(userRepository.findById(owner.getId())).thenReturn(Optional.of(owner));
		when(feedRepository.findById(feed.getId())).thenReturn(Optional.of(feed));

		feedService.deleteFeed(owner.getId(), feed.getId());

		verify(feedRepository, times(1)).delete(feed);
	}

	@Test
	@DisplayName("존재하지 않는 유저로 피드 삭제 실패")
	void deleteFeed_userNotFound_fail() {
		when(userRepository.findById(owner.getId())).thenReturn(Optional.empty());

		assertThrows(CustomException.class,
			() -> feedService.deleteFeed(owner.getId(), feed.getId()));
		verify(feedRepository, never()).delete(any());
	}

	@Test
	@DisplayName("존재하지 않는 피드 삭제 실패")
	void deleteFeed_feedNotFound_fail() {
		when(userRepository.findById(owner.getId())).thenReturn(Optional.of(owner));
		when(feedRepository.findById(999L)).thenReturn(Optional.empty());

		assertThrows(CustomException.class,
			() -> feedService.deleteFeed(owner.getId(), 999L));
		verify(feedRepository, never()).delete(any());
	}

	@Test
	@DisplayName("타인의 피드 삭제 시 권한 없음 예외")
	void deleteFeed_notOwner_fail() {
		when(userRepository.findById(otherUser.getId())).thenReturn(Optional.of(otherUser));
		when(feedRepository.findById(feed.getId())).thenReturn(Optional.of(feed));

		assertThrows(IllegalArgumentException.class,
			() -> feedService.deleteFeed(otherUser.getId(), feed.getId()));
		verify(feedRepository, never()).delete(any());
	}
}