package com.jhw.potd.service;

import java.time.LocalDateTime;
import java.util.List;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import com.jhw.potd.controller.dto.request.ContentRequest;
import com.jhw.potd.controller.dto.response.FeedCursorResponse;
import com.jhw.potd.controller.dto.response.FeedResponse;
import com.jhw.potd.domain.Feed;
import com.jhw.potd.domain.User;
import com.jhw.potd.global.S3ClientService;
import com.jhw.potd.global.dto.CustomException;
import com.jhw.potd.global.dto.ErrorCode;
import com.jhw.potd.repository.FeedRepository;
import com.jhw.potd.repository.FollowRepository;
import com.jhw.potd.repository.LikeRepository;
import com.jhw.potd.repository.UserRepository;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class FeedService {
	private final S3ClientService s3ClientService;
	private final FeedRepository feedRepository;
	private final LikeRepository likeRepository;
	private final FollowRepository followRepository;
	private final UserRepository userRepository;

	@Transactional
	public void publishFeed(Long userId, ContentRequest request, MultipartFile file) {
		User user = userRepository.findById(userId).orElseThrow(() -> new CustomException(ErrorCode.USER_NOT_FOUND));
		String imgUrl = s3ClientService.improvedUploadImage(file);
		Feed feed = Feed.builder().user(user).imgUrl(imgUrl).content(request.getContent()).build();
		feedRepository.save(feed);
	}

	public FeedResponse getFeed(Long loginUserId, Long feedId) {
		Feed feed = feedRepository.findById(feedId).orElseThrow(() ->
			new CustomException(ErrorCode.FEED_NOT_FOUND));
		User loginUser = resolveLoginUser(loginUserId);
		return toResponse(feed, loginUser);
	}

	public Page<FeedResponse> getFeeds(Long loginUserId, int page, int size) {
		Pageable pageable = PageRequest.of(page, size);
		Page<Feed> feeds = feedRepository.findAllByOrderByCreatedAtDesc(pageable);
		User loginUser = resolveLoginUser(loginUserId);
		return feeds.map(feed -> toResponse(feed, loginUser));
	}

	public FeedCursorResponse cursorGetFeeds(Long loginUserId, LocalDateTime cursor, int size) {
		Pageable limit = PageRequest.of(0, size);
		List<Feed> feeds = cursor == null
			? feedRepository.findFirstPageOrderByCreatedAtDesc(limit)
			: feedRepository.findByCreatedAtLessThanOrderByCreatedAtDesc(cursor, limit);
		User loginUser = resolveLoginUser(loginUserId);
		List<FeedResponse> items = feeds.stream().map(feed -> toResponse(feed, loginUser)).toList();
		LocalDateTime nextCursor = feeds.isEmpty() ? null : feeds.get(feeds.size() - 1).getCreatedAt();
		boolean hasNext = feeds.size() == size;
		return new FeedCursorResponse(items, nextCursor, hasNext);
	}

	@Transactional
	public void deleteFeed(Long userId, Long feedId) {
		User user = userRepository.findById(userId).orElseThrow(() -> new CustomException(ErrorCode.USER_NOT_FOUND));

		Feed feed = feedRepository.findById(feedId).orElseThrow(() ->
			new CustomException(ErrorCode.FEED_NOT_FOUND));
		if (!feed.getUser().getId().equals(user.getId())) {
			throw new IllegalArgumentException("게시글 삭제 권한이 없습니다.");
		}
		feedRepository.delete(feed);
	}

	private User resolveLoginUser(Long loginUserId) {
		if (loginUserId == null) {
			return null;
		}
		return userRepository.getReferenceById(loginUserId);
	}

	private FeedResponse toResponse(Feed feed, User loginUser) {
		boolean isLike = loginUser != null && likeRepository.existsByUserAndFeed(loginUser, feed);
		boolean authorFollowing = loginUser != null
			&& !loginUser.getId().equals(feed.getUser().getId())
			&& followRepository.existsByFollowerAndFollowing(loginUser, feed.getUser());
		return new FeedResponse(feed, isLike, authorFollowing);
	}
}