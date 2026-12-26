package com.jhw.potd.controller.dto.response;

import java.time.LocalDateTime;
import java.util.List;

import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor
public class FeedCursorResponse {
	private List<FeedResponse> items;
	private LocalDateTime nextCursor;
	private boolean hasNext;
}
