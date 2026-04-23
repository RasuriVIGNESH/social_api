package com.vignesh.social_api.service;

import com.vignesh.social_api.DTO.CreateCommentRequest;
import com.vignesh.social_api.DTO.CreatePostRequest;
import com.vignesh.social_api.entity.Author;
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

    @Autowired
    private ViralityService viralityService;

    @Autowired
    private NotificationService notificationService;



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
                        HttpStatus.NOT_FOUND, "Post not found: " + postId));
        if (!viralityService.checkDepth(request.getDepthLevel())) {
            throw new ResponseStatusException(HttpStatus.TOO_MANY_REQUESTS,
                    "Thread depth limit of 20 exceeded.");
        }
        boolean isBot = Author.BOT.equals(request.getAuthorType());

        if (isBot) {
            if (!viralityService.checkDepth(request.getDepthLevel())) {
                throw new ResponseStatusException(HttpStatus.TOO_MANY_REQUESTS,
                        "Thread depth limit of 20 exceeded.");
            }

            if (!viralityService.checkAndIncrementBotCount(postId)) {
                throw new ResponseStatusException(HttpStatus.TOO_MANY_REQUESTS,
                        "Bot reply limit of 100 reached for this post.");
            }
            Long humanId = request.getHumanOwnerId();
            if (humanId != null && !viralityService.checkAndSetCooldown(request.getAuthorId(), humanId)) {
                viralityService.decrementBotCount(postId);
                throw new ResponseStatusException(HttpStatus.TOO_MANY_REQUESTS,
                        "Cooldown active: this bot already interacted within 10 minutes.");
            }
            viralityService.addBotReplyScore(postId);
            if (humanId != null) {
                notificationService.handleBotInteraction(humanId, "Bot#" + request.getAuthorId(), postId);
            }
        } else {
            viralityService.addHumanCommentScore(postId);
        }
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
                        HttpStatus.NOT_FOUND, "Post not found: " + postId));

        post.setLikes(post.getLikes() + 1);
        viralityService.addHumanLikeScore(postId);   // ← update Redis score
        return postRepository.save(post);
    }
}