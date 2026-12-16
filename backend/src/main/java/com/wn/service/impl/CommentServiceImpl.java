package com.wn.service.impl;

import com.wn.entity.Comment;
import com.wn.mapper.CommentMapper;
import com.wn.service.CommentService;
import com.wn.service.PointsService;
import com.wn.utils.ResponseEntity;
import com.github.pagehelper.PageHelper;
import com.github.pagehelper.PageInfo;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
public class CommentServiceImpl implements CommentService {

    @Autowired
    private CommentMapper commentMapper;

    @Autowired
    private PointsService pointsService;

    @Override
    public ResponseEntity addComment(Comment comment, Long userId) {
        comment.setUserId(userId);
        int result = commentMapper.insert(comment);
        if (result > 0) {
            pointsService.addPoints(comment.getUserId(), 2, "COMMENT", "评论帖子");
            return ResponseEntity.ok().msg("评论成功，获得2积分");
        }
        return ResponseEntity.error().msg("评论失败");
    }

    @Override
    public ResponseEntity getCommentsByPost(Long postId, Integer pageNum, Integer pageSize) {
        PageHelper.startPage(pageNum, pageSize);
        List<Comment> comments = commentMapper.findByPostId(postId);
        PageInfo<Comment> pageInfo = new PageInfo<>(comments);
        Map<String, Object> result = new HashMap<>();
        result.put("list", comments);
        result.put("total", pageInfo.getTotal());
        result.put("pageNum", pageInfo.getPageNum());
        result.put("pageSize", pageInfo.getPageSize());
        return ResponseEntity.ok(result);
    }

    @Override
    public ResponseEntity deleteComment(Long id, Long userId, boolean admin) {
        Comment comment = commentMapper.findById(id);
        if (comment == null) {
            return ResponseEntity.error().msg("评论不存在");
        }
        if (!admin && !userId.equals(comment.getUserId())) {
            return ResponseEntity.error().code(403).msg("只能删除自己的评论");
        }
        int result = commentMapper.deleteById(id);
        if (result > 0) {
            return ResponseEntity.ok().msg("删除成功");
        }
        return ResponseEntity.error().msg("删除失败");
    }
}
