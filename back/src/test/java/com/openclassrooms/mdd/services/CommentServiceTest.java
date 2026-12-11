package com.openclassrooms.mdd.services;

import com.openclassrooms.mdd.dto.CommentResponse;
import com.openclassrooms.mdd.mappers.CommentMapper;
import com.openclassrooms.mdd.models.Comment;
import com.openclassrooms.mdd.repository.CommentRepository;
import jakarta.persistence.EntityNotFoundException;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.*;

@Tag("CommentServiceTest")
@DisplayName("Comment service")
@ExtendWith(MockitoExtension.class)
class CommentServiceTest {
    @Mock
    private CommentRepository commentRepository;

    @Mock
    private CommentMapper commentMapper;

    @Mock
    private PostService postService;

    @InjectMocks
    private CommentService commentService;

    @Nested
    @Tag("CommentFind")
    @DisplayName("Find comments by post")
    class CommentFind {
        @Test
        @DisplayName("Find should return mapped comments for an existing post")
        void findAllByPostId_shouldReturnMappedComments() {
            int postId = 12;
            List<Comment> comments = List.of(new Comment("comment"));
            List<CommentResponse> expected = List.of(new CommentResponse("comment", "comment-author"));
            when(postService.existById(postId)).thenReturn(true);
            when(commentRepository.findAllByPost_Id(postId)).thenReturn(comments);
            when(commentMapper.toDto(comments)).thenReturn(expected);

            assertThat(commentService.findAllByPostId(postId)).isSameAs(expected);
        }

        @Test
        @DisplayName("Find should return an empty list when the post has no comments")
        void findAllByPostId_shouldReturnEmptyList_whenPostHasNoComments() {
            int postId = 12;
            when(postService.existById(postId)).thenReturn(true);
            when(commentRepository.findAllByPost_Id(postId)).thenReturn(List.of());
            when(commentMapper.toDto(List.of())).thenReturn(List.of());

            assertThat(commentService.findAllByPostId(postId)).isEmpty();
        }

        @Test
        @DisplayName("Find should throw when the post does not exist")
        void findAllByPostId_shouldThrow_whenPostDoesNotExist() {
            int postId = 12;
            when(postService.existById(postId)).thenReturn(false);

            assertThatThrownBy(() -> commentService.findAllByPostId(postId))
                    .isInstanceOf(EntityNotFoundException.class)
                    .hasMessage("No post found with id: 12");

            verifyNoInteractions(commentRepository, commentMapper);
        }
    }
}
