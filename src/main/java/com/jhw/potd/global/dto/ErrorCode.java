package com.jhw.potd.global.dto;

import org.springframework.http.HttpStatus;

import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor
public enum ErrorCode {

	// 400 BAD_REQUEST: 잘못된 요청
	INVALID_PASSWORD(HttpStatus.BAD_REQUEST, "비밀번호가 일치하지 않습니다."),
	INVALID_EMAIL(HttpStatus.BAD_REQUEST, "가입되지 않은 이메일입니다."),
	INVALID_INPUT_VALUE(HttpStatus.BAD_REQUEST, "입력값이 올바르지 않습니다."),
	INVALID_IMAGE_FILE(HttpStatus.BAD_REQUEST, "유효하지 않은 이미지 파일입니다."),

	// 500 INTERNAL_SERVER_ERROR: 서버 내부 오류
	FILE_UPLOAD_FAILED(HttpStatus.INTERNAL_SERVER_ERROR, "파일 업로드에 실패했습니다."),
	FILE_DOWNLOAD_FAILED(HttpStatus.INTERNAL_SERVER_ERROR, "파일 다운로드에 실패했습니다."),

	// 404 NOT_FOUND: 리소스를 찾을 수 없음
	USER_NOT_FOUND(HttpStatus.NOT_FOUND, "해당 유저 정보를 찾을 수 없습니다."),
	FEED_NOT_FOUND(HttpStatus.NOT_FOUND, "해당 게시글을 찾을 수 없습니다."),
	COMMENT_NOT_FOUND(HttpStatus.NOT_FOUND, "해당 게시글을 찾을 수 없습니다."),
	// 409 CONFLICT: 데이터 중복
	DUPLICATE_EMAIL(HttpStatus.CONFLICT, "이미 가입된 이메일입니다."),
	DUPLICATE_NICKNAME(HttpStatus.CONFLICT, "사용중인 닉네임입니다."),
	// 401 UNAUTHORIZED : 권한 없음/ 인증 실패
	SC_UNAUTHORIZED(HttpStatus.UNAUTHORIZED, "로그인 후 이용할 수 있습니다."),
	// 403 FORBIDDEN : 권한 부족
	COMMENT_DELETE_FORBIDDEN(HttpStatus.FORBIDDEN, "댓글 삭제 권한이 없습니다.");
	private final HttpStatus status;
	private final String message;
}
