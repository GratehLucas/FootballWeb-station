package com.wn.service;

import com.wn.entity.User;
import com.wn.utils.ResponseEntity;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
public class PointsServiceTest {

    @Autowired
    private UserService userService;

    @Autowired
    private PointsService pointsService;

    @Test
    public void testAddPoints() {
        User user = new User();
        user.setEmail("test_points_" + System.currentTimeMillis() + "@example.com");
        user.setPassword("123456");
        user.setUsername("testpoints");

        ResponseEntity registerResponse = userService.register(user);
        assertEquals(200, registerResponse.getCode());

        User found = userService.getUserByEmail(user.getEmail());
        assertNotNull(found);

        ResponseEntity addResponse = pointsService.addPoints(found.getId(), 100, "TEST", "测试积分");
        assertEquals(200, addResponse.getCode());

        ResponseEntity pointsResponse = pointsService.getUserPoints(found.getId());
        assertEquals(200, pointsResponse.getCode());
    }

    @Test
    public void testGetPointsHistory() {
        User user = new User();
        user.setEmail("test_history_" + System.currentTimeMillis() + "@example.com");
        user.setPassword("123456");
        user.setUsername("testhistory");

        ResponseEntity registerResponse = userService.register(user);
        assertEquals(200, registerResponse.getCode());

        User found = userService.getUserByEmail(user.getEmail());
        assertNotNull(found);

        pointsService.addPoints(found.getId(), 50, "TEST1", "测试1");
        pointsService.addPoints(found.getId(), 30, "TEST2", "测试2");

        ResponseEntity historyResponse = pointsService.getPointsHistory(found.getId());
        assertEquals(200, historyResponse.getCode());
    }
}
