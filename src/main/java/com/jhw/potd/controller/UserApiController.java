package com.jhw.potd.controller;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.jhw.potd.controller.dto.request.LoginRequest;
import com.jhw.potd.controller.dto.request.SignUpRequest;
import com.jhw.potd.controller.dto.response.UserProfileResponse;
import com.jhw.potd.global.LoginUser;
import com.jhw.potd.global.dto.ApiResponse;
import com.jhw.potd.service.FollowService;
import com.jhw.potd.service.UserService;

import lombok.RequiredArgsConstructor;

@RestController
@RequiredArgsConstructor
@RequestMapping("/users/v1")
public class UserApiController {

	private final UserService userService;
	private final FollowService followService;

	@PostMapping("/sign-up")
	public void signUp(@RequestBody SignUpRequest req) {
		userService.signUp(req);
	}

	@PostMapping("/login")
	public void login(@RequestBody LoginRequest req) {
		userService.login(req);
	}

	@PostMapping("/logout")
	public void logout(Long userId) {
		userService.logout(userId);
	}

	@GetMapping("/my")
	public ResponseEntity<ApiResponse<UserProfileResponse>> getMyProfile(@LoginUser Long userId,
		@RequestParam(defaultValue = "0") int page,
		@RequestParam(defaultValue = "20") int size) {
		return ResponseEntity.ok(ApiResponse.success(userService.getMyProfile(userId, page, size)));
	}

	@GetMapping("/profile")
	public ResponseEntity<ApiResponse<UserProfileResponse>> getUserProfile(@RequestParam Long targetId,
		@RequestParam(defaultValue = "0") int page,
		@RequestParam(defaultValue = "20") int size) {
		return ResponseEntity.ok(ApiResponse.success(userService.getProfile(targetId, page, size)));
	}

	@PostMapping("/{targetId}/follow")
	public void follow(@LoginUser Long userId, @PathVariable Long targetId) {
		followService.follow(userId, targetId);
	}

	@DeleteMapping("/{targetId}/unfollow")
	public void unfollow(@LoginUser Long userId, @PathVariable Long targetId) {
		followService.unfollow(userId, targetId);
	}
}
