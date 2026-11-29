package com.neyotech.platform;

import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;

@SpringBootTest(properties = {
		"spring.ai.openai.api-key=test",
		"spring.datasource.url=jdbc:h2:mem:testdb",
		"spring.ai.vectorstore.pgvector.initialize-schema=false"
})
class SpringAiRagPlatformApplicationTests {

	@Test
	void contextLoads() {
	}

}
