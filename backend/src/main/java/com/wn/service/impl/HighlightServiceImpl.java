package com.wn.service.impl;

import com.wn.entity.Highlight;
import com.wn.mapper.HighlightMapper;
import com.wn.service.HighlightService;
import com.wn.utils.ResponseEntity;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import java.util.List;

@Service
public class HighlightServiceImpl implements HighlightService {

    @Autowired
    private HighlightMapper highlightMapper;

    @Override
    public List<Highlight> getList() {
        return highlightMapper.findAll();
    }

    @Override
    public List<Highlight> getAllList() {
        return highlightMapper.findAllAdmin();
    }

    @Override
    public ResponseEntity add(Highlight highlight) {
        highlight.setStatus(1);  // 默认启用
        int result = highlightMapper.insert(highlight);
        if (result > 0) {
            return ResponseEntity.ok().msg("添加成功");
        }
        return ResponseEntity.error().msg("添加失败");
    }

    @Override
    public ResponseEntity update(Highlight highlight) {
        Highlight exist = highlightMapper.findById(highlight.getId());
        if (exist == null) {
            return ResponseEntity.error().msg("看点不存在");
        }
        int result = highlightMapper.update(highlight);
        if (result > 0) {
            return ResponseEntity.ok().msg("更新成功");
        }
        return ResponseEntity.error().msg("更新失败");
    }

    @Override
    public ResponseEntity delete(Long id) {
        Highlight exist = highlightMapper.findById(id);
        if (exist == null) {
            return ResponseEntity.error().msg("看点不存在");
        }
        int result = highlightMapper.deleteById(id);
        if (result > 0) {
            return ResponseEntity.ok().msg("删除成功");
        }
        return ResponseEntity.error().msg("删除失败");
    }

    @Override
    public ResponseEntity batchDelete(List<Long> ids) {
        if (ids == null || ids.isEmpty()) {
            return ResponseEntity.error().msg("请选择要删除的看点");
        }
        int successCount = 0;
        for (Long id : ids) {
            int result = highlightMapper.deleteById(id);
            if (result > 0) successCount++;
        }
        return ResponseEntity.ok().msg("成功删除 " + successCount + " 条数据");
    }

    @Override
    public ResponseEntity updateStatus(Long id, Integer status) {
        Highlight highlight = highlightMapper.findById(id);
        if (highlight == null) {
            return ResponseEntity.error().msg("看点不存在");
        }
        highlight.setStatus(status);
        int result = highlightMapper.update(highlight);
        if (result > 0) {
            String msg = status == 1 ? "已启用" : "已禁用";
            return ResponseEntity.ok().msg(msg);
        }
        return ResponseEntity.error().msg("操作失败");
    }
}
