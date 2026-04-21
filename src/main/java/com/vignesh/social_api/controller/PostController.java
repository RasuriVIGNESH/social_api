package com.vignesh.social_api.controller;

import com.vignesh.social_api.DTO.CreateCommentRequest;
import com.vignesh.social_api.DTO.CreatePostRequest;
import com.vignesh.social_api.DTO.LikeRequest;
import com.vignesh.social_api.entity.Comment;
import com.vignesh.social_api.entity.Post;
import com.vignesh.social_api.service.PostService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/posts")
public class PostController {

    @Autowired
    private PostService postService;

    @PostMapping
    public ResponseEntity<Post> createPost(@RequestBody CreatePostRequest request) {
        Post created = postService.createPost(request);
        return ResponseEntity.status(HttpStatus.CREATED).body(created);
    }

    @PostMapping("/{postId}/comments")
    public ResponseEntity<Comment> addCommentToPost(
            @PathVariable Long postId,
            @RequestBody CreateCommentRequest request) {
        Comment comment = postService.addCommentToPost(postId, request);
        return ResponseEntity.status(HttpStatus.CREATED).body(comment);
    }


    @PostMapping("/{postId}/like")
    public ResponseEntity<Post> likePost(
            @PathVariable Long postId,
            @RequestBody LikeRequest request) {
        Post updated = postService.likePost(postId, request.getUserId());
        return ResponseEntity.ok(updated);
    }
}