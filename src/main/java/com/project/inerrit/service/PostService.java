package com.project.inerrit.service;
import com.project.inerrit.dto.PostDto;
import com.project.inerrit.entity.Post;
import com.project.inerrit.enums.Category;
import com.project.inerrit.response.Response;
import org.springframework.data.domain.Page;
import org.springframework.data.jpa.repository.NativeQuery;
import org.springframework.data.jpa.repository.Query;

import java.util.List;

public interface PostService {

    PostDto createPost(PostDto postDto);
    PostDto getPostById(Long id);
    List<PostDto> getAllPosts(int page, int size);
    List<PostDto> getPostsByUserId(Long userId);
    List<PostDto> findByCategory(Category category, int page, int size);
    List<PostDto> getPostsByLocation(String location);
    List<PostDto> getLatestPosts();
    List<PostDto> getTopLikedPosts();
    List<PostDto> searchPosts(String keyword);
    PostDto updatePost(Long id, PostDto postDto);
    void deletePost(Long id);
    PostDto likePost(Long id);
    PostDto unlikePost(Long id);
    void deleteAllPosts();
    List<PostDto> getRecentPosts(int minutes);
}
