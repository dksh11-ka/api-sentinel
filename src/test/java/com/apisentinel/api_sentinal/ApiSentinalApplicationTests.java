package com.apisentinel.api_sentinal;

import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;

@SpringBootTest(
        webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT,
        properties = {
                "api.sentinel.scheduler.enabled=false",
                "spring.mail.host=localhost"
        }
)
class ApiSentinalApplicationTests {

	@Test
	void contextLoads() {
	}

}
