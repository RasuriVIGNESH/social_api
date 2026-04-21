package com.vignesh.social_api.service;

import com.vignesh.social_api.DTO.CreateCommentRequest;
import com.vignesh.social_api.DTO.CreatePostRequest;
import com.vignesh.social_api.entity.Comment;
import com.vignesh.social_api.entity.Post;

public interface iService {
    Post createPost(CreatePostRequest request);
    Comment addCommentToPost(Long postId, CreateCommentRequest request);
    Post likePost(Long postId, Long userId);
}