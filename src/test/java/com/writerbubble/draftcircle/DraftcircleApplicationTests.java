package com.writerbubble.draftcircle;

import com.writerbubble.draftcircle.config.AppConfig;
import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.annotation.Import;
import org.springframework.test.context.ActiveProfiles;

@SpringBootTest(classes = { DraftcircleApplication.class, AppConfig.class })
@Import(AppConfig.class)
@ActiveProfiles("test")
class DraftcircleApplicationTests {

    @Test
    void contextLoads() {
    }


}
