package com.wn.controller;

import com.wn.entity.Comment;
import com.wn.service.CommentService;
import com.wn.utils.ResponseEntity;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import jakarta.servlet.http.HttpServletRequest;
import com.wn.utils.RequestAuth;

@RestController
@RequestMapping("/api/comment")
@CrossOrigin
public class CommentController {

    @Autowired
    private CommentService commentService;

    @PostMapping("/add")
    public ResponseEntity addComment(@RequestBody Comment comment, HttpServletRequest request) {
        Long userId = RequestAuth.userId(request);
        return userId == null ? ResponseEntity.error().code(401).msg("请先登录")
                : commentService.addComment(comment, userId);
    }

    @GetMapping("/post/{postId}")
    public ResponseEntity getCommentsByPost(
            @PathVariable Long postId,
            @RequestParam(defaultValue = "1") Integer pageNum,
            @RequestParam(defaultValue = "10") Integer pageSize) {
        return commentService.getCommentsByPost(postId, pageNum, pageSize);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity deleteComment(@PathVariable Long id, HttpServletRequest request) {
        Long userId = RequestAuth.userId(request);
        return userId == null ? ResponseEntity.error().code(401).msg("请先登录")
                : commentService.deleteComment(id, userId, RequestAuth.isAdmin(request));
    }
}
