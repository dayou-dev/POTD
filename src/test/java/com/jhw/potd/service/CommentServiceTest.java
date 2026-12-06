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
import org.springframework.test.util.ReflectionTestUtils;

import com.jhw.potd.controller.dto.request.ContentRequest;
import com.jhw.potd.controller.dto.response.CommentResponse;
import com.jhw.potd.domain.Comment;
import com.jhw.potd.domain.Feed;
import com.jhw.potd.domain.User;
import com.jhw.potd.domain.UserRole;
import com.jhw.potd.global.dto.CustomException;
import com.jhw.potd.repository.CommentRepository;
import com.jhw.potd.repository.FeedRepository;
import com.jhw.potd.repository.UserRepository;

@ExtendWith(MockitoExtension.class)
public class CommentServiceTest {

	@InjectMocks
	CommentService commentService;
	@Mock
	CommentRepository commentRepository;
	@Mock
	FeedRepository feedRepository;
	@Mock
	UserRepository userRepository;

	private User feedOwner;
	private User commenter;
	private User stranger;
	private Feed feed;
	private Comment comment;

	@BeforeEach
	void setUp() {
		feedOwner = new User(1L, "owner@email.com", "pwd", "owner", UserRole.USER);
		commenter = new User(2L, "commenter@email.com", "pwd", "commenter", UserRole.USER);
		stranger = new User(3L, "stranger@email.com", "pwd", "stranger", UserRole.USER);

		feed = Feed.builder().user(feedOwner).imgUrl("img").content("feed-content").build();
		ReflectionTestUtils.setField(feed, "id", 10L);

		comment = Comment.builder().user(commenter).feed(feed).content("hi").build();
		ReflectionTestUtils.setField(comment, "id", 100L);
	}

	// === Create ===

	@Test
	@DisplayName("댓글 작성 성공")
	void publishComment_success() {
		when(userRepository.findById(commenter.getId())).thenReturn(Optional.of(commenter));
		when(feedRepository.findById(feed.getId())).thenReturn(Optional.of(feed));
		ContentRequest request = new ContentRequest("hello");

		commentService.publishComment(commenter.getId(), feed.getId(), request);

		verify(commentRepository, times(1)).save(any(Comment.class));
	}

	@Test
	@DisplayName("존재하지 않는 유저로 댓글 작성 실패")
	void publishComment_userNotFound_fail() {
		when(userRepository.findById(commenter.getId())).thenReturn(Optional.empty());
		ContentRequest request = new ContentRequest("hello");

		assertThrows(CustomException.class,
			() -> commentService.publishComment(commenter.getId(), feed.getId(), request));
		verify(commentRepository, never()).save(any());
	}

	@Test
	@DisplayName("존재하지 않는 피드에 댓글 작성 실패")
	void publishComment_feedNotFound_fail() {
		when(userRepository.findById(commenter.getId())).thenReturn(Optional.of(commenter));
		when(feedRepository.findById(999L)).thenReturn(Optional.empty());
		ContentRequest request = new ContentRequest("hello");

		assertThrows(CustomException.class,
			() -> commentService.publishComment(commenter.getId(), 999L, request));
		verify(commentRepository, never()).save(any());
	}

	// === Read ===

	@Test
	@DisplayName("피드 댓글 목록 조회 성공")
	void getComments_success() {
		Pageable pageable = PageRequest.of(0, 10);
		Page<Comment> page = new PageImpl<>(List.of(comment), pageable, 1);
		when(feedRepository.findById(feed.getId())).thenReturn(Optional.of(feed));
		when(commentRepository.findAllByFeed(eq(feed), any(Pageable.class))).thenReturn(page);

		Page<CommentResponse> result = commentService.getComments(feed.getId(), 0, 10);

		assertEquals(1, result.getTotalElements());
		assertEquals(comment.getId(), result.getContent().getFirst().getCommentId());
		assertEquals(commenter.getId(), result.getContent().getFirst().getUserId());
	}

	@Test
	@DisplayName("존재하지 않는 피드의 댓글 목록 조회 실패")
	void getComments_feedNotFound_fail() {
		when(feedRepository.findById(999L)).thenReturn(Optional.empty());

		assertThrows(CustomException.class,
			() -> commentService.getComments(999L, 0, 10));
		verify(commentRepository, never()).findAllByFeed(any(), any());
	}

	// === Delete ===

	@Test
	@DisplayName("댓글 작성자가 본인 댓글 삭제 성공")
	void deleteComment_byCommenter_success() {
		when(userRepository.findById(commenter.getId())).thenReturn(Optional.of(commenter));
		when(commentRepository.findById(comment.getId())).thenReturn(Optional.of(comment));

		commentService.deleteComment(commenter.getId(), comment.getId());

		verify(commentRepository, times(1)).delete(comment);
	}

	@Test
	@DisplayName("피드 주인이 자신의 피드 댓글 삭제 성공")
	void deleteComment_byFeedOwner_success() {
		when(userRepository.findById(feedOwner.getId())).thenReturn(Optional.of(feedOwner));
		when(commentRepository.findById(comment.getId())).thenReturn(Optional.of(comment));

		commentService.deleteComment(feedOwner.getId(), comment.getId());

		verify(commentRepository, times(1)).delete(comment);
	}

	@Test
	@DisplayName("존재하지 않는 유저로 댓글 삭제 실패")
	void deleteComment_userNotFound_fail() {
		when(userRepository.findById(commenter.getId())).thenReturn(Optional.empty());

		assertThrows(CustomException.class,
			() -> commentService.deleteComment(commenter.getId(), comment.getId()));
		verify(commentRepository, never()).delete(any());
	}

	@Test
	@DisplayName("존재하지 않는 댓글 삭제 실패")
	void deleteComment_commentNotFound_fail() {
		when(userRepository.findById(commenter.getId())).thenReturn(Optional.of(commenter));
		when(commentRepository.findById(999L)).thenReturn(Optional.empty());

		assertThrows(CustomException.class,
			() -> commentService.deleteComment(commenter.getId(), 999L));
		verify(commentRepository, never()).delete(any());
	}

	@Test
	@DisplayName("작성자도 피드 주인도 아닌 유저의 댓글 삭제 시 권한 없음 예외")
	void deleteComment_notAuthorized_fail() {
		when(userRepository.findById(stranger.getId())).thenReturn(Optional.of(stranger));
		when(commentRepository.findById(comment.getId())).thenReturn(Optional.of(comment));

		assertThrows(CustomException.class,
			() -> commentService.deleteComment(stranger.getId(), comment.getId()));
		verify(commentRepository, never()).delete(any());
	}
}