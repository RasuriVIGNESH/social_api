package com.vignesh.social_api.service;

import com.vignesh.social_api.DTO.CreateCommentRequest;
import com.vignesh.social_api.DTO.CreatePostRequest;
import com.vignesh.social_api.entity.Comment;
import com.vignesh.social_api.entity.Post;
import com.vignesh.social_api.repository.CommentRepository;
import com.vignesh.social_api.repository.PostRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

@Service
public class PostService implements iService {

    @Autowired
    private PostRepository postRepository;

    @Autowired
    private CommentRepository commentRepository;

    @Override
    public Post createPost(CreatePostRequest request) {
        Post post = new Post(
                request.getAuthorType(),
                request.getAuthorId(),
                request.getContent()
        );
        return postRepository.save(post);
    }

    @Override
    public Comment addCommentToPost(Long postId, CreateCommentRequest request) {
        postRepository.findById(postId)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Post not found with id: " + postId));

        Comment comment = new Comment(
                postId,
                request.getAuthorId(),
                request.getAuthorType(),
                request.getContent(),
                request.getDepthLevel()
        );
        return commentRepository.save(comment);
    }

    @Override
    public Post likePost(Long postId, Long userId) {
        Post post = postRepository.findById(postId)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Post not found with id: " + postId));

        post.setLikes(post.getLikes() + 1);
        return postRepository.save(post);
    }
}