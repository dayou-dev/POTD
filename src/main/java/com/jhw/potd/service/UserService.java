package com.jhw.potd.service;

import static com.jhw.potd.global.SessionConstant.*;

import java.util.List;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.jhw.potd.controller.dto.response.FeedResponse;
import com.jhw.potd.global.dto.CustomException;
import com.jhw.potd.global.dto.ErrorCode;
import com.jhw.potd.global.encryption.EncryptPasswordEncoder;
import com.jhw.potd.repository.FeedRepository;
import com.jhw.potd.controller.dto.request.LoginRequest;
import com.jhw.potd.controller.dto.request.SignUpRequest;
import com.jhw.potd.controller.dto.response.UserProfileResponse;
import com.jhw.potd.repository.UserRepository;
import com.jhw.potd.domain.Feed;
import com.jhw.potd.domain.User;

import jakarta.persistence.EntityNotFoundException;
import jakarta.servlet.http.HttpSession;
import lombok.RequiredArgsConstructor;

@Service
@Transactional(readOnly = true)
@RequiredArgsConstructor
public class UserService {

	private final UserRepository userRepository;
	private final FeedRepository feedRepository;
	private final EncryptPasswordEncoder encoder;
	private final HttpSession session;

	@Transactional
	public void signUp(SignUpRequest req) {
		if (userRepository.existsByEmail(req.getEmail())) {
			throw new CustomException(ErrorCode.DUPLICATE_EMAIL);
		}
		if (userRepository.existsByNickname(req.getNickname())) {
			throw new CustomException(ErrorCode.DUPLICATE_NICKNAME);
		}
		User user = User.builder()
			.email(req.getEmail())
			.password(encoder.encode(req.getPassword()))
			.nickname(req.getNickname())
			.build();
		userRepository.save(user);
	}

	@Transactional
	public void login(LoginRequest req) {
		if (!userRepository.existsByEmail(req.getEmail())) {
			throw new CustomException(ErrorCode.INVALID_EMAIL);
		}
		User user = userRepository.findByEmailAndPassword(
				req.getEmail(),
				encoder.encode(req.getPassword()))
			.orElseThrow(() -> new CustomException(ErrorCode.USER_NOT_FOUND));
		session.setAttribute(USER_ID, user.getId());
	}

	@Transactional
	public void logout(Long userId) {
		if (session.getAttribute(USER_ID) != null) {
			session.removeAttribute(USER_ID);
		}
	}

	public UserProfileResponse getMyProfile(Long userId, int page, int size) {
		User user = userRepository.findById(userId).orElseThrow(() -> new CustomException(ErrorCode.USER_NOT_FOUND));
		Pageable pageable = PageRequest.of(page, size);
		Page<Feed> feeds = feedRepository.findAllByUser(user, pageable);
		return new UserProfileResponse(user.getId(), user.getNickname(),
			feeds.map(feed -> new FeedResponse(feed, false, false)));
	}

	public UserProfileResponse getProfile(Long targetId, int page, int size) {
		User user = userRepository.findById(targetId).orElseThrow(() -> new CustomException(ErrorCode.USER_NOT_FOUND));
		Pageable pageable = PageRequest.of(page, size);
		Page<Feed> feeds = feedRepository.findAllByUser(user, pageable);
		return new UserProfileResponse(user.getId(), user.getNickname(),
			feeds.map(feed -> new FeedResponse(feed, false, false)));
	}

	public Object getLoginUser() {
		return session.getAttribute(USER_ID);
	}
}
