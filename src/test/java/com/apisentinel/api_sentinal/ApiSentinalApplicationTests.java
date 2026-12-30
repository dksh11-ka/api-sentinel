package com.apisentinel.api_sentinal;

import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;

@SpringBootTest(properties = "api.sentinel.scheduler.enabled=false")
class ApiSentinalApplicationTests {

	@Test
	void contextLoads() {
	}

}
