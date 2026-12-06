package com.jhw.potd.fixture;

import org.springframework.test.util.ReflectionTestUtils;

import com.jhw.potd.domain.Comment;
import com.jhw.potd.domain.Feed;
import com.jhw.potd.domain.User;
import com.jhw.potd.domain.UserRole;

public final class TestFixture {

	public static final String DEFAULT_PASSWORD = "pwd";
	public static final String DEFAULT_IMG_URL = "img";
	public static final String DEFAULT_FEED_CONTENT = "content";

	private TestFixture() {
	}

	public static User user(Long id, String name) {
		return user(id, name, DEFAULT_PASSWORD);
	}

	public static User user(Long id, String name, String password) {
		return new User(id, name + "@email.com", password, name, UserRole.USER);
	}

	public static Feed feed(Long id, User user) {
		return feed(id, user, DEFAULT_FEED_CONTENT, DEFAULT_IMG_URL);
	}

	public static Feed feed(Long id, User user, String content, String imgUrl) {
		Feed feed = Feed.builder()
			.user(user)
			.imgUrl(imgUrl)
			.content(content)
			.build();
		ReflectionTestUtils.setField(feed, "id", id);
		return feed;
	}

	public static Comment comment(Long id, User user, Feed feed, String content) {
		Comment comment = Comment.builder()
			.user(user)
			.feed(feed)
			.content(content)
			.build();
		ReflectionTestUtils.setField(comment, "id", id);
		return comment;
	}
}