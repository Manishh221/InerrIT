package com.project.inerrit.restController;

import com.project.inerrit.dto.CommentDto;
import com.project.inerrit.service.CommentService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/posts/{postId}/comments")
@RequiredArgsConstructor
public class CommentController {

    private final CommentService commentService;

    // POST /api/posts/{postId}/comments
    @PostMapping
    public ResponseEntity<?> addComment(
            @PathVariable Long postId,
            @RequestBody CommentDto dto,
            @AuthenticationPrincipal UserDetails principal) {

        CommentDto created = commentService.addComment(postId, principal.getUsername(), dto);
        return ResponseEntity.ok(Map.of("data", created, "message", "Comment added"));
    }

    // GET /api/posts/{postId}/comments?page=0&size=20
    @GetMapping
    public ResponseEntity<?> getComments(
            @PathVariable Long postId,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size) {

        Pageable pageable = PageRequest.of(page, size);
        Page<CommentDto> result = commentService.getCommentsByPost(postId, pageable);
        return ResponseEntity.ok(Map.of("data", result));
    }

    // PUT /api/posts/{postId}/comments/{commentId}
    @PutMapping("/{commentId}")
    public ResponseEntity<?> updateComment(
            @PathVariable Long postId,
            @PathVariable Long commentId,
            @RequestBody CommentDto dto,
            @AuthenticationPrincipal UserDetails principal) {

        CommentDto updated = commentService.updateComment(commentId, principal.getUsername(), dto);
        return ResponseEntity.ok(Map.of("data", updated, "message", "Comment updated"));
    }

    // DELETE /api/posts/{postId}/comments/{commentId}
    @DeleteMapping("/{commentId}")
    public ResponseEntity<?> deleteComment(
            @PathVariable Long postId,
            @PathVariable Long commentId,
            @AuthenticationPrincipal UserDetails principal) {

        commentService.deleteComment(commentId, principal.getUsername());
        return ResponseEntity.ok(Map.of("message", "Comment deleted"));
    }

    // POST /api/posts/{postId}/comments/{commentId}/like
    @PostMapping("/{commentId}/like")
    public ResponseEntity<?> likeComment(
            @PathVariable Long postId,
            @PathVariable Long commentId) {

        CommentDto liked = commentService.likeComment(commentId);
        return ResponseEntity.ok(Map.of("data", liked));
    }
}