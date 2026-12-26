package com.jhw.potd.repository;

import java.time.LocalDateTime;
import java.util.List;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import com.jhw.potd.domain.Feed;
import com.jhw.potd.domain.User;


public interface FeedRepository extends JpaRepository<Feed, Long> {
	Page<Feed> findAllByUser(User user,Pageable pageable);
	@EntityGraph(attributePaths = {"user"})
	Page<Feed> findAllByOrderByCreatedAtDesc(Pageable pageable);

	@EntityGraph(attributePaths = {"user"})
	List<Feed> findByCreatedAtLessThanOrderByCreatedAtDesc(LocalDateTime cursor, Pageable pageable);

	@EntityGraph(attributePaths = {"user"})
	@Query("SELECT f FROM Feed f ORDER BY f.createdAt DESC")
	List<Feed> findFirstPageOrderByCreatedAtDesc(Pageable pageable);
}
