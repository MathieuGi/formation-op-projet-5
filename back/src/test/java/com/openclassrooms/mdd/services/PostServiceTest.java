package com.openclassrooms.mdd.services;

import com.openclassrooms.mdd.dto.PostResponse;
import com.openclassrooms.mdd.mappers.PostMapper;
import com.openclassrooms.mdd.models.Post;
import com.openclassrooms.mdd.repository.PostRepository;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.when;

@Tag("PostServiceTest")
@DisplayName("Post service")
@ExtendWith(MockitoExtension.class)
class PostServiceTest {
    @Mock
    private PostRepository postRepository;

    @Mock
    private PostMapper postMapper;

    @InjectMocks
    private PostService postService;

    @Test
    @DisplayName("FindAll should return mapped posts")
    void findAll_shouldReturnMappedPosts() {
        List<Post> posts = List.of(new Post("Post title", "Post content"));
        List<PostResponse> expected = List.of(new PostResponse());
        when(postRepository.findAll()).thenReturn(posts);
        when(postMapper.toDto(posts)).thenReturn(expected);

        assertThat(postService.findAll()).isSameAs(expected);
    }

    @Test
    @DisplayName("FindAll should return an empty list when there are no posts")
    void findAll_shouldReturnEmptyList_whenThereAreNoPosts() {
        when(postRepository.findAll()).thenReturn(List.of());
        when(postMapper.toDto(List.of())).thenReturn(List.of());

        assertThat(postService.findAll()).isEmpty();
    }
}
