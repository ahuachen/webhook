package com.example.webhook;

import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;

/**
 * 主应用测试类
 */
@SpringBootTest
@ActiveProfiles("test")
class WebhookApplicationTests {

    @Test
    void contextLoads() {
        // 验证应用上下文可以正常加载
    }

    @Test
    void applicationStarts() {
        // 验证应用可以正常启动
        WebhookApplication.main(new String[]{});
    }
}