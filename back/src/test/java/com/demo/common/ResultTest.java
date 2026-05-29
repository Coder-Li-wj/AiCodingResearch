package com.demo.common;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class ResultTest {

    @Test
    void okWithDataShouldReturnCode200() {
        Result<String> result = Result.ok("hello");

        assertEquals(200, result.getCode());
        assertEquals("ok", result.getMessage());
        assertEquals("hello", result.getData());
    }

    @Test
    void okMessageShouldReturnCode200AndNullData() {
        Result<Void> result = Result.okMessage("操作成功");

        assertEquals(200, result.getCode());
        assertEquals("操作成功", result.getMessage());
        assertNull(result.getData());
    }

    @Test
    void failShouldReturnErrorCodeAndMessage() {
        Result<Void> result = Result.fail(401, "用户名或密码错误");

        assertEquals(401, result.getCode());
        assertEquals("用户名或密码错误", result.getMessage());
        assertNull(result.getData());
    }
}
