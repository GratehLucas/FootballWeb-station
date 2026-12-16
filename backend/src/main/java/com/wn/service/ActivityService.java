package com.wn.service;

import com.wn.entity.Activity;
import com.wn.utils.ResponseEntity;
import java.util.List;

public interface ActivityService {
    List<Activity> getList();
    ResponseEntity add(Activity activity);
    ResponseEntity update(Activity activity);
    ResponseEntity delete(Long id);
}
