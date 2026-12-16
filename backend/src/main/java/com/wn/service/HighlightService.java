package com.wn.service;

import com.wn.entity.Highlight;
import com.wn.utils.ResponseEntity;
import java.util.List;

public interface HighlightService {
    List<Highlight> getList();

    List<Highlight> getAllList();  // 新增：获取所有（包括禁用的）

    ResponseEntity add(Highlight highlight);

    ResponseEntity update(Highlight highlight);

    ResponseEntity delete(Long id);

    ResponseEntity batchDelete(List<Long> ids);  // 新增：批量删除

    ResponseEntity updateStatus(Long id, Integer status);  // 新增：更新状态
}
