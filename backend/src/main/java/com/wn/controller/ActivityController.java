package com.wn.controller;

import com.wn.entity.Activity;
import com.wn.service.ActivityService;
import com.wn.utils.ResponseEntity;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/activity")
@CrossOrigin
public class ActivityController {

    @Autowired
    private ActivityService activityService;

    @GetMapping("/list")
    public ResponseEntity getList() {
        List<Activity> list = activityService.getList();
        return ResponseEntity.ok(list);
    }

    @PostMapping("/add")
    public ResponseEntity add(@RequestBody Activity activity) {
        return activityService.add(activity);
    }

    @PutMapping("/update")
    public ResponseEntity update(@RequestBody Activity activity) {
        return activityService.update(activity);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity delete(@PathVariable Long id) {
        return activityService.delete(id);
    }
}
