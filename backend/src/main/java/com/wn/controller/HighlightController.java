package com.wn.controller;

import com.wn.entity.Highlight;
import com.wn.service.HighlightService;
import com.wn.utils.ResponseEntity;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import jakarta.servlet.http.HttpServletRequest;
import com.wn.utils.RequestAuth;

@RestController
@RequestMapping("/api")
@CrossOrigin
public class HighlightController {

    @Autowired
    private HighlightService highlightService;

    /**
     * 前台获取看点列表（只返回启用的）
     */
    @GetMapping("/highlight/list")
    public ResponseEntity getList() {
        List<Highlight> list = highlightService.getList();
        return ResponseEntity.ok(list);
    }

    /**
     * 后台管理：获取所有看点
     */
    @GetMapping("/admin/highlight/list")
    public ResponseEntity getAllList(HttpServletRequest request) {
        if (!RequestAuth.isAdmin(request)) return ResponseEntity.error().code(403).msg("需要管理员权限");
        List<Highlight> list = highlightService.getAllList();
        return ResponseEntity.ok(list);
    }

    /**
     * 添加看点
     */
    @PostMapping("/admin/highlight/add")
    public ResponseEntity add(@RequestBody Highlight highlight, HttpServletRequest request) {
        if (!RequestAuth.isAdmin(request)) return ResponseEntity.error().code(403).msg("需要管理员权限");
        return highlightService.add(highlight);
    }

    /**
     * 更新看点
     */
    @PostMapping("/admin/highlight/update")

    public ResponseEntity update(@RequestBody Highlight highlight, HttpServletRequest request) {
        if (!RequestAuth.isAdmin(request)) return ResponseEntity.error().code(403).msg("需要管理员权限");
        return highlightService.update(highlight);
    }

    /**
     * 删除看点
     */
    @DeleteMapping("/admin/highlight/{id}")
    public ResponseEntity delete(@PathVariable Long id, HttpServletRequest request) {
        if (!RequestAuth.isAdmin(request)) return ResponseEntity.error().code(403).msg("需要管理员权限");
        return highlightService.delete(id);
    }

    /**
     * 批量删除
     */
    @DeleteMapping("/admin/highlight/batch")
    public ResponseEntity batchDelete(@RequestBody List<Long> ids, HttpServletRequest request) {
        if (!RequestAuth.isAdmin(request)) return ResponseEntity.error().code(403).msg("需要管理员权限");
        return highlightService.batchDelete(ids);
    }

    /**
     * 更新看点状态
     */
    @PutMapping("/admin/highlight/status/{id}")
    public ResponseEntity updateStatus(@PathVariable Long id, @RequestParam Integer status, HttpServletRequest request) {
        if (!RequestAuth.isAdmin(request)) return ResponseEntity.error().code(403).msg("需要管理员权限");
        return highlightService.updateStatus(id, status);
    }
}
