package com.project.inerrit.service.ServiceImpl;

import com.project.inerrit.dto.PostDto;
import com.project.inerrit.dto.UserDto;
import com.project.inerrit.entity.Post;
import com.project.inerrit.entity.User;
import com.project.inerrit.enums.Category;
import com.project.inerrit.globalExceptionHandler.PostNotFoundException;
import com.project.inerrit.globalExceptionHandler.UserNotFoundException;
import com.project.inerrit.repository.PostRepository;
import com.project.inerrit.repository.UserRepository;
import com.project.inerrit.service.PostService;
import lombok.RequiredArgsConstructor;
import org.modelmapper.ModelMapper;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Transactional
public class PostServiceImpl implements PostService {

    private final PostRepository postRepository;
    private final UserRepository userRepository;
    private final ModelMapper modelMapper;

    @Override
    public PostDto createPost(PostDto postDto) {

        User user = userRepository.findByEmail(postDto.getUserId())
                .orElseThrow(() -> new UserNotFoundException("User not found with id: " + postDto.getUserId()));

        Post post = new Post();
        post.setUser(user);
        post.setTitle(postDto.getTitle());
        post.setContent(postDto.getContent());
        post.setCategory(postDto.getCategory());
        post.setLocation(postDto.getLocation());
        post.setAnonymous(postDto.getAnonymous() != null ? postDto.getAnonymous() : false);
        post.setLikeCount(0);
        post.setCommentCount(0);

        user.setPostCount(user.getPostCount() + 1);
        userRepository.save(user);

        Post saved = postRepository.save(post);
        return mapToDto(saved);
    }

    @Override
    @Transactional(readOnly = true)
    public PostDto getPostById(Long id) {
        Post post = postRepository.findById(id)
                .orElseThrow(() -> new PostNotFoundException("Post not found with id: " + id));
        return mapToDto(post);
    }

    @Override
    @Transactional(readOnly = true)
    public List<PostDto> getAllPosts(int page, int size) {
        Pageable pageable =
                PageRequest.of(page, size, Sort.by("createdAt").descending());
        Page<Post> allPosts = postRepository.findAll(pageable);
        return allPosts
                .stream()
                .map(this::mapToDto)
                .collect(Collectors.toList());
    }

    @Override
    @Transactional(readOnly = true)
    public List<PostDto> getPostsByUserId(Long userId) {
        return postRepository.findByUserIdOrderByCreatedAtDesc(userId)
                .stream()
                .map(this::mapToDto)
                .collect(Collectors.toList());
    }

    @Override
    @Transactional(readOnly = true)
    public List<PostDto> findByCategory(Category category, int page, int size) {
        Pageable pageable = PageRequest.of(page, size, Sort.by("createdAt").descending());
        Page<Post> post = postRepository.findByCategory(category, pageable);

        return post.stream()
                .map(this::mapToDto)
                .toList();

    }

    @Override
    @Transactional(readOnly = true)
    public List<PostDto> getPostsByLocation(String location) {
        return postRepository.findByLocation(location)
                .stream()
                .map(this::mapToDto)
                .collect(Collectors.toList());
    }

    @Override
    @Transactional(readOnly = true)
    public List<PostDto> getLatestPosts() {
        return postRepository.findByOrderByCreatedAtDesc()
                .stream()
                .map(this::mapToDto)
                .collect(Collectors.toList());
    }

    @Override
    @Transactional(readOnly = true)
    public List<PostDto> getTopLikedPosts() {
        return postRepository.findTopByLikes()
                .stream()
                .map(this::mapToDto)
                .collect(Collectors.toList());
    }

    @Override
    @Transactional(readOnly = true)
    public List<PostDto> searchPosts(String keyword) {
        return postRepository.searchByKeyword(keyword)
                .stream()
                .map(this::mapToDto)
                .collect(Collectors.toList());
    }

    @Override
    public PostDto updatePost(Long id, PostDto postDto) {
        Post post = postRepository.findById(id)
                .orElseThrow(() -> new PostNotFoundException("Post not found with id: " + id));

        if (postDto.getTitle() != null) post.setTitle(postDto.getTitle());
        if (postDto.getContent() != null) post.setContent(postDto.getContent());
        if (postDto.getCategory() != null) post.setCategory(postDto.getCategory());
        if (postDto.getLocation() != null) post.setLocation(postDto.getLocation());
        if (postDto.getAnonymous() != null) post.setAnonymous(postDto.getAnonymous());

        return mapToDto(postRepository.save(post));
    }

    @Override
    public void deletePost(Long id) {
        Post post = postRepository.findById(id)
                .orElseThrow(() -> new PostNotFoundException("Post not found with id: " + id));

        User user = post.getUser();
        user.setPostCount(Math.max(0, user.getPostCount() - 1));
        userRepository.save(user);

        postRepository.deleteById(id);
    }

    @Override
    public PostDto likePost(Long id) {
        Post post = postRepository.findById(id)
                .orElseThrow(() -> new PostNotFoundException("Post not found with id: " + id));
        post.setLikeCount(post.getLikeCount() + 1);
        return mapToDto(postRepository.save(post));
    }

    @Override
    public PostDto unlikePost(Long id) {
        Post post = postRepository.findById(id)
                .orElseThrow(() -> new PostNotFoundException("Post not found with id: " + id));
        post.setLikeCount(Math.max(0, post.getLikeCount() - 1));
        return mapToDto(postRepository.save(post));
    }

    @Override
    public List<PostDto> getRecentPosts(int minutes) {

        LocalDateTime time = LocalDateTime.now().minusMinutes(minutes);

        List<Post> posts = postRepository.findPostsAfter(time);

        return posts.stream()
                .map(this::mapToDto)
                .toList();
    }

    @Override
    public void deleteAllPosts() {
        postRepository.deleteAll();
    }

    private PostDto mapToDto(Post post) {
        PostDto dto = new PostDto();
        dto.setId(post.getId());
        dto.setUserId(post.getUser().getEmail());
        dto.setTitle(post.getTitle());
        dto.setContent(post.getContent());
        dto.setCategory(post.getCategory());
        dto.setLocation(post.getLocation());
        dto.setAnonymous(post.getAnonymous());
        dto.setLikeCount(post.getLikeCount());
        dto.setCommentCount(post.getCommentCount());
        dto.setCreatedAt(post.getCreatedAt());
        dto.setUpdatedAt(post.getUpdatedAt());

        if (!post.getAnonymous()) {
            dto.setUserDto(modelMapper.map(post.getUser(), UserDto.class));
        }
        return dto;
    }
}
