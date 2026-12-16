package com.wn.service;

import com.wn.entity.User;
import com.wn.utils.MD5Util;
import com.wn.utils.ResponseEntity;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
public class UserServiceTest {

    @Autowired
    private UserService userService;

    @Test
    public void testMD5Encrypt() {
        String password = "test123";
        String encrypted = MD5Util.encrypt(password);
        assertNotNull(encrypted);
        assertFalse(encrypted.isEmpty());
        assertTrue(MD5Util.verify(password, encrypted));
    }

    @Test
    public void testRegister() {
        User user = new User();
        user.setEmail("test_" + System.currentTimeMillis() + "@example.com");
        user.setPassword("123456");
        user.setUsername("testuser");

        ResponseEntity response = userService.register(user);
        assertEquals(200, response.getCode());
        assertEquals("注册成功", response.getMsg());
    }

    @Test
    public void testLogin() {
        User user = new User();
        user.setEmail("test_login@example.com");
        user.setPassword("123456");

        ResponseEntity registerResponse = userService.register(user);
        assertEquals(200, registerResponse.getCode());

        ResponseEntity loginResponse = userService.login(user);
        assertEquals(200, loginResponse.getCode());
        assertNotNull(loginResponse.getData());
    }

    @Test
    public void testGetUserById() {
        User user = new User();
        user.setEmail("test_get@example.com");
        user.setPassword("123456");
        user.setUsername("testget");

        ResponseEntity registerResponse = userService.register(user);
        assertEquals(200, registerResponse.getCode());

        User found = userService.getUserByEmail("test_get@example.com");
        assertNotNull(found);
        assertEquals("test_get@example.com", found.getEmail());
    }
}
