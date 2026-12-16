package com.wn.service.impl;

import com.wn.entity.Activity;
import com.wn.mapper.ActivityMapper;
import com.wn.service.ActivityService;
import com.wn.utils.ResponseEntity;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import java.util.List;

@Service
public class ActivityServiceImpl implements ActivityService {

    @Autowired
    private ActivityMapper activityMapper;

    @Override
    public List<Activity> getList() {
        return activityMapper.findAll();
    }

    @Override
    public ResponseEntity add(Activity activity) {
        int result = activityMapper.insert(activity);
        if (result > 0) {
            return ResponseEntity.ok().msg("添加成功");
        }
        return ResponseEntity.error().msg("添加失败");
    }

    @Override
    public ResponseEntity update(Activity activity) {
        int result = activityMapper.update(activity);
        if (result > 0) {
            return ResponseEntity.ok().msg("更新成功");
        }
        return ResponseEntity.error().msg("更新失败");
    }

    @Override
    public ResponseEntity delete(Long id) {
        int result = activityMapper.deleteById(id);
        if (result > 0) {
            return ResponseEntity.ok().msg("删除成功");
        }
        return ResponseEntity.error().msg("删除失败");
    }
}
