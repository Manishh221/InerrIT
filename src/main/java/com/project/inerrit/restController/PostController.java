package com.project.inerrit.restController;

import com.project.inerrit.dto.PostDto;
import com.project.inerrit.entity.User;
import com.project.inerrit.enums.Category;
import com.project.inerrit.globalExceptionHandler.UserNotFoundException;
import com.project.inerrit.repository.UserRepository;
import com.project.inerrit.response.Response;
import com.project.inerrit.service.PostService;
import jakarta.validation.Valid;
import lombok.AllArgsConstructor;
import lombok.RequiredArgsConstructor;
import org.apache.catalina.core.ApplicationContext;
import org.apache.tomcat.util.http.parser.Authorization;
import org.springframework.data.domain.Page;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContext;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/posts")
@RequiredArgsConstructor
public class PostController {
    
    private final PostService postService;
    private final UserRepository  userRepository;

    @PostMapping
    public ResponseEntity<PostDto> createPost(@RequestBody @Valid PostDto postDto, Authentication authentication) {

        String email = authentication.getName();
        postDto.setUserId(email);

        return ResponseEntity.status(HttpStatus.CREATED)
                .body(postService.createPost(postDto));
    }

    @GetMapping("/{id}")
    public ResponseEntity<PostDto> getPostById(@PathVariable Long id) {
        return ResponseEntity.ok(postService.getPostById(id));
    }

    @GetMapping
    public ResponseEntity<List<PostDto>> getAllPosts(
            @RequestParam(defaultValue = "0") int page, @RequestParam(defaultValue = "10") int size) {
        return ResponseEntity.ok(postService.getAllPosts(page,size));
    }

    @GetMapping("/user/{userId}")
    public ResponseEntity<List<PostDto>> getPostsByUserId(@PathVariable Long userId) {
        return ResponseEntity.ok(postService.getPostsByUserId(userId));
    }

    @GetMapping("/category/{category}")
    public ResponseEntity<List<PostDto>> getPostsByCategory(
            @RequestParam(defaultValue = "0") int page, @RequestParam(defaultValue = "10") int size,
            @PathVariable Category category) {
        return ResponseEntity.ok(postService.findByCategory(category, page, size));
    }

    @GetMapping("/location/{location}")
    public ResponseEntity<List<PostDto>> getPostsByLocation(@PathVariable String location) {
        return ResponseEntity.ok(postService.getPostsByLocation(location));
    }


    @GetMapping("/latest")
    public ResponseEntity<List<PostDto>> getLatestPosts() {
        return ResponseEntity.ok(postService.getLatestPosts());
    }

    @GetMapping("/top-liked")
    public ResponseEntity<List<PostDto>> getTopLikedPosts() {
        return ResponseEntity.ok(postService.getTopLikedPosts());
    }

    @GetMapping("/search")
    public ResponseEntity<List<PostDto>> searchPosts(@RequestParam String keyword) {
        return ResponseEntity.ok(postService.searchPosts(keyword));
    }

    @PutMapping("/{id}")
    public ResponseEntity<PostDto> updatePost(
            @PathVariable Long id,
            @RequestBody @Valid PostDto postDto) {
        return ResponseEntity.ok(postService.updatePost(id, postDto));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<String> deletePost(@PathVariable Long id) {
        postService.deletePost(id);
        return ResponseEntity.ok().build();
    }

    @PreAuthorize("hasRole('ADMIN')")
    @DeleteMapping("/deleteAllPosts")
    public ResponseEntity<Void> deleteAllPosts() {
        postService.deleteAllPosts();
        return ResponseEntity.noContent().build();
    }

    @PatchMapping("/{id}/like")
    public ResponseEntity<PostDto> likePost(@PathVariable Long id) {
        System.out.println(SecurityContextHolder.getContext().getAuthentication().getName());
        return ResponseEntity.ok(postService.likePost(id));
    }

    @PatchMapping("/{id}/unlike")
    public ResponseEntity<PostDto> unlikePost(@PathVariable Long id) {
        return ResponseEntity.ok(postService.unlikePost(id));
    }

    @GetMapping("/recent")
    public ResponseEntity<?> getRecentPosts(
            @RequestParam(defaultValue = "5") int minutes) {
        List<PostDto> posts = postService.getRecentPosts(minutes);
        return ResponseEntity.ok(posts);

    }
}
