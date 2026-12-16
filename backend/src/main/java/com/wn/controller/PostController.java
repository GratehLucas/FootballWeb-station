package com.wn.controller;

import com.wn.entity.Post;
import com.wn.entity.User;
import com.wn.service.PostService;
import com.wn.utils.JWTUtil;
import com.wn.utils.ResponseEntity;
import com.wn.utils.TokenEnum;
import jakarta.servlet.http.HttpSession;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.Map;
import jakarta.servlet.http.HttpServletRequest;
import com.wn.utils.RequestAuth;

@RestController
@RequestMapping("/api/post")
@CrossOrigin
public class PostController {

    @Autowired
    private PostService postService;

    @PostMapping("/create")
    public ResponseEntity createPost(@RequestBody Post post,
                                     @RequestHeader("Authorization") String token) {
        // 验证 Token
        if (token == null || token.isEmpty()) {
            return ResponseEntity.error().msg("请先登录");
        }

        // 去掉 "Bearer " 前缀（如果存在）
        if (token.startsWith("Bearer ")) {
            token = token.substring(7);
        }

        // 验证 Token 是否有效
        TokenEnum tokenStatus = JWTUtil.verify(token);
        if (tokenStatus != TokenEnum.TOKENSUCCESS) {
            if (tokenStatus == TokenEnum.TOKENEXPIRE) {
                return ResponseEntity.error().msg("登录已过期，请重新登录");
            }
            return ResponseEntity.error().msg("无效的Token，请重新登录");
        }

        // 从 Token 获取用户ID
        Long userId = JWTUtil.getUserId(token);
        if (userId == null) {
            return ResponseEntity.error().msg("Token无效");
        }

        // 设置帖子作者ID
        post.setUserId(userId);

        return postService.createPost(post);
    }

    // 修改 getMyPosts 接口
    @GetMapping("/my")
    public ResponseEntity getMyPosts(
            @RequestHeader("Authorization") String token,
            @RequestParam(defaultValue = "1") Integer pageNum,
            @RequestParam(defaultValue = "10") Integer pageSize) {

        // 验证 Token
        if (token == null || token.isEmpty()) {
            return ResponseEntity.error().msg("请先登录");
        }
        if (token.startsWith("Bearer ")) {
            token = token.substring(7);
        }

        TokenEnum tokenStatus = JWTUtil.verify(token);
        if (tokenStatus != TokenEnum.TOKENSUCCESS) {
            return ResponseEntity.error().msg("请先登录");
        }

        Long userId = JWTUtil.getUserId(token);
        if (userId == null) {
            return ResponseEntity.error().msg("Token无效");
        }

        return postService.getMyPosts(userId, pageNum, pageSize);
    }

    // 修改点赞接口
    @PostMapping("/{id}/like")
    public ResponseEntity likePost(@PathVariable Long id,
                                   @RequestHeader("Authorization") String token) {
        // 验证 Token（同上）
        if (token == null || token.isEmpty()) {
            return ResponseEntity.error().msg("请先登录");
        }
        if (token.startsWith("Bearer ")) {
            token = token.substring(7);
        }

        TokenEnum tokenStatus = JWTUtil.verify(token);
        if (tokenStatus != TokenEnum.TOKENSUCCESS) {
            return ResponseEntity.error().msg("请先登录");
        }

        Long userId = JWTUtil.getUserId(token);
        if (userId == null) {
            return ResponseEntity.error().msg("Token无效");
        }

        return postService.likePost(id, userId);
    }

    // 修改收藏接口
    @PostMapping("/{id}/collect")
    public ResponseEntity collectPost(@PathVariable Long id,
                                      @RequestHeader("Authorization") String token) {
        // 验证 Token（同上）
        if (token == null || token.isEmpty()) {
            return ResponseEntity.error().msg("请先登录");
        }
        if (token.startsWith("Bearer ")) {
            token = token.substring(7);
        }

        TokenEnum tokenStatus = JWTUtil.verify(token);
        if (tokenStatus != TokenEnum.TOKENSUCCESS) {
            return ResponseEntity.error().msg("请先登录");
        }

        Long userId = JWTUtil.getUserId(token);
        if (userId == null) {
            return ResponseEntity.error().msg("Token无效");
        }

        return postService.collectPost(id, userId);
    }

    // ========== 查询接口（注意：具体路径要放在 {id} 前面） ==========

    @GetMapping("/hot")
    public ResponseEntity getHotPosts(@RequestParam(defaultValue = "3") Integer limit) {
        return postService.getHotPosts(limit);
    }

    @GetMapping("/search")
    public ResponseEntity searchPosts(
            @RequestParam String keyword,
            @RequestParam(defaultValue = "1") Integer pageNum,
            @RequestParam(defaultValue = "10") Integer pageSize) {
        return postService.searchPosts(keyword, pageNum, pageSize);
    }

    @GetMapping("/list")
    public ResponseEntity getPostList(
            @RequestParam(defaultValue = "1") Integer pageNum,
            @RequestParam(defaultValue = "10") Integer pageSize,
            @RequestParam(required = false) Long categoryId) {
        return postService.getPostList(pageNum, pageSize, categoryId);
    }



    // 这个必须放在最后，因为 {id} 会匹配任何路径
    @GetMapping("/{id}")
    public ResponseEntity getPostById(@PathVariable Long id) {
        return postService.getPostById(id);
    }

    // ========== 操作接口 ==========

    @PutMapping("/update")
    public ResponseEntity updatePost(@RequestBody Post post, HttpServletRequest request) {
        Long userId = RequestAuth.userId(request);
        return userId == null ? ResponseEntity.error().code(401).msg("请先登录")
                : postService.updatePost(post, userId, RequestAuth.isAdmin(request));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity deletePost(@PathVariable Long id, HttpServletRequest request) {
        Long userId = RequestAuth.userId(request);
        return userId == null ? ResponseEntity.error().code(401).msg("请先登录")
                : postService.deletePost(id, userId, RequestAuth.isAdmin(request));
    }


}
