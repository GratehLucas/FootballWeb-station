package com.wn.service;

import com.wn.entity.Comment;
import com.wn.utils.ResponseEntity;

public interface CommentService {

    ResponseEntity addComment(Comment comment, Long userId);

    ResponseEntity getCommentsByPost(Long postId, Integer pageNum, Integer pageSize);

    ResponseEntity deleteComment(Long id, Long userId, boolean admin);
}
