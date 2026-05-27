package com.library;

import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;

/**
 * SpringBoot应用启动测试
 */
@SpringBootTest
@ActiveProfiles("test")
class LibraryManagementApplicationTests {

    @Test
    void contextLoads() {
        // 测试Spring上下文是否能够正常加载
    }

    @Test
    void applicationStarts() {
        // 测试应用是否能够正常启动
        System.out.println("✅ 应用启动测试通过");
    }
}
