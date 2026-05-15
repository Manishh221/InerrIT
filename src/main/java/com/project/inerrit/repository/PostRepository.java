package com.project.inerrit.repository;

import com.project.inerrit.dto.PostDto;
import com.project.inerrit.entity.Post;
import com.project.inerrit.enums.Category;
import com.project.inerrit.response.Response;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;

@Repository
public interface PostRepository extends JpaRepository<Post, Long> {

    List<Post> findByUserId(Long userId) ;
    Page<Post> findByCategory(Category category,  Pageable pageable);
    List<Post> findByLocation(String location);
    List<Post> findByAnonymousFalse();
    List<Post> findByOrderByCreatedAtDesc();
    List<Post> findByUserIdOrderByCreatedAtDesc(Long userId);
    List<Post> findByCategoryOrderByCreatedAtDesc(Category category);

    @Query("SELECT p FROM Post p WHERE p.title LIKE %:keyword% OR p.content LIKE %:keyword%")
    List<Post> searchByKeyword(@Param("keyword") String keyword);

    @Query("SELECT p FROM Post p ORDER BY p.likeCount DESC")
    List<Post> findTopByLikes();

    @Query("SELECT p FROM Post p WHERE p.createdAt >= :time")
    List<Post> findPostsAfter(LocalDateTime time);

}
