package com.writerbubble.draftcircle;

import com.writerbubble.draftcircle.config.AppConfig;
import com.writerbubble.draftcircle.controllers.PingController;
import com.writerbubble.draftcircle.services.UserService;
import com.writerbubble.draftcircle.services.users.EmailVerificationService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.ApplicationContext;
import org.springframework.context.annotation.Import;
import org.springframework.test.context.ActiveProfiles;

import static org.assertj.core.api.Assertions.assertThat;


@SpringBootTest(classes = { DraftcircleApplication.class, AppConfig.class })
@Import(AppConfig.class)
@ActiveProfiles("test")
class DraftcircleApplicationTests {
    @Autowired
    private ApplicationContext applicationContext;

    @Autowired
    private PingController pingController;


    @Test
    void contextLoads() {
    }

    @Test
    void applicationContextContainsExpectedBeans() {
        assertThat(applicationContext.getBean(UserService.class)).isNotNull();
        assertThat(applicationContext.getBean(EmailVerificationService.class)).isNotNull();
    }





    @Test
    void controllersLoadCorrectly() {
        assertThat(pingController).isNotNull();
    }

    @Test
    void securityConfigurationIsActive() {
        assertThat(applicationContext.getBean("springSecurityFilterChain")).isNotNull();
    }

}
