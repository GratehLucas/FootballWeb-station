package com.wn.service.impl;

import com.wn.entity.Post;
import com.wn.entity.PostLike;
import com.wn.mapper.PostLikeMapper;
import com.wn.mapper.PostMapper;
import com.wn.service.PostService;
import com.wn.service.PointsService;
import com.wn.utils.ResponseEntity;
import com.github.pagehelper.PageHelper;
import com.github.pagehelper.PageInfo;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
public class PostServiceImpl implements PostService {

    @Autowired
    private PostMapper postMapper;

    @Autowired
    private PointsService pointsService;

    @Autowired
    private PostLikeMapper postLikeMapper;

    @Override
    public ResponseEntity createPost(Post post) {
        post.setViewCount(0);
        post.setLikeCount(0);
        post.setStatus(1);
        int result = postMapper.insert(post);
        if (result > 0) {
            pointsService.addPoints(post.getUserId(), 5, "POST", "发布帖子");
            return ResponseEntity.ok().msg("发帖成功，获得5积分");
        }
        return ResponseEntity.error().msg("发帖失败");
    }

    @Override
    public ResponseEntity getPostById(Long id) {
        Post post = postMapper.findById(id);
        if (post == null) {
            return ResponseEntity.error().msg("帖子不存在");
        }
        postMapper.incrementViewCount(id);
        return ResponseEntity.ok(post);
    }

    @Override
    public ResponseEntity getPostList(Integer pageNum, Integer pageSize, Long categoryId) {
        PageHelper.startPage(pageNum, pageSize);
        List<Post> posts;
        if (categoryId != null) {
            posts = postMapper.findByCategory(categoryId);
        } else {
            posts = postMapper.findAll();
        }
        PageInfo<Post> pageInfo = new PageInfo<>(posts);
        Map<String, Object> result = new HashMap<>();
        result.put("list", posts);
        result.put("total", pageInfo.getTotal());
        result.put("pageNum", pageInfo.getPageNum());
        result.put("pageSize", pageInfo.getPageSize());
        return ResponseEntity.ok(result);
    }

    @Override
    public ResponseEntity updatePost(Post post, Long userId, boolean admin) {
        Post existPost = postMapper.findById(post.getId());
        if (existPost == null) {
            return ResponseEntity.error().msg("帖子不存在");
        }
        if (!admin && !userId.equals(existPost.getUserId())) {
            return ResponseEntity.error().code(403).msg("只能修改自己的帖子");
        }
        int result = postMapper.update(post);
        if (result > 0) {
            return ResponseEntity.ok().msg("更新成功");
        }
        return ResponseEntity.error().msg("更新失败");
    }

    @Override
    public ResponseEntity deletePost(Long id, Long userId, boolean admin) {
        Post post = postMapper.findById(id);
        if (post == null) {
            return ResponseEntity.error().msg("帖子不存在");
        }
        if (!admin && !userId.equals(post.getUserId())) {
            return ResponseEntity.error().code(403).msg("只能删除自己的帖子");
        }
        // 改为调用逻辑删除
        int result = postMapper.softDeleteById(id);
        if (result > 0) {
            return ResponseEntity.ok().msg("删除成功");
        }
        return ResponseEntity.error().msg("删除失败");
    }

    @Override
    @Transactional
    public ResponseEntity likePost(Long postId, Long userId) {
        Post post = postMapper.findById(postId);
        if (post == null) {
            return ResponseEntity.error().msg("帖子不存在");
        }

        // 检查是否已点赞
        PostLike existing = postLikeMapper.findByPostAndUser(postId, userId);

        if (existing != null) {
            // 已点赞 → 取消点赞
            postLikeMapper.delete(postId, userId);
            postMapper.decrementLikeCount(postId);
            return ResponseEntity.ok().msg("已取消点赞");
        } else {
            // 未点赞 → 添加点赞
            PostLike postLike = new PostLike();
            postLike.setPostId(postId);
            postLike.setUserId(userId);
            postLikeMapper.insert(postLike);
            postMapper.incrementLikeCount(postId);
            pointsService.addPoints(userId, 1, "LIKE", "点赞帖子");
            return ResponseEntity.ok().msg("点赞成功，获得1积分");
        }
    }

    @Override
    public ResponseEntity collectPost(Long postId, Long userId) {
        Post post = postMapper.findById(postId);
        if (post == null) {
            return ResponseEntity.error().msg("帖子不存在");
        }
        return ResponseEntity.ok().msg("收藏成功");
    }

    @Override
    public ResponseEntity searchPosts(String keyword, Integer pageNum, Integer pageSize) {
        PageHelper.startPage(pageNum, pageSize);
        List<Post> posts = postMapper.search(keyword);
        PageInfo<Post> pageInfo = new PageInfo<>(posts);
        Map<String, Object> result = new HashMap<>();
        result.put("list", posts);
        result.put("total", pageInfo.getTotal());
        result.put("pageNum", pageInfo.getPageNum());
        result.put("pageSize", pageInfo.getPageSize());
        return ResponseEntity.ok(result);
    }

    @Override
    public ResponseEntity getHotPosts(Integer limit) {
        List<Post> posts = postMapper.findHotPosts(limit);
        return ResponseEntity.ok(posts);
    }

    @Override
    public ResponseEntity getMyPosts(Long userId, Integer pageNum, Integer pageSize) {
        PageHelper.startPage(pageNum, pageSize);
        List<Post> posts = postMapper.findByUserId(userId);
        PageInfo<Post> pageInfo = new PageInfo<>(posts);
        Map<String, Object> result = new HashMap<>();
        result.put("list", posts);
        result.put("total", pageInfo.getTotal());
        result.put("pageNum", pageInfo.getPageNum());
        result.put("pageSize", pageInfo.getPageSize());
        return ResponseEntity.ok(result);
    }
}
