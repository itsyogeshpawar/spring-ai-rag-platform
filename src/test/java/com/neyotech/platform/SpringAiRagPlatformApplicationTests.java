package com.neyotech.platform;

import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;

@SpringBootTest(properties = {
		"spring.ai.openai.api-key=test",
		"spring.datasource.url=jdbc:h2:mem:testdb"
})
class SpringAiRagPlatformApplicationTests {

	@Test
	void contextLoads() {
	}

}
