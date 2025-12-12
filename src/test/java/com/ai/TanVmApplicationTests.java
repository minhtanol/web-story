package com.ai;

import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.TestPropertySource;

@SpringBootTest
@TestPropertySource(properties = {
		"spring.ai.openai.api-key=sk-test",
		"spring.ai.vectorstore.qdrant.host=localhost",
		"spring.ai.vectorstore.qdrant.port=6333"
})
class TanVmApplicationTests {

	@Test
	void contextLoads() {
		// Basic context loading test
	}
}