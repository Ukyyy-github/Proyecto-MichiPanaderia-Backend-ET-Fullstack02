package com.michipanaderia.michipanaderia;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.condition.EnabledIfEnvironmentVariable;
import org.springframework.boot.test.context.SpringBootTest;

/**
 * Prueba de integración: levanta el contexto completo y se conecta a una base de datos real.
 * Solo se ejecuta si el entorno define DB_URL (además de DB_USER, DB_PASSWORD y JWT_SECRET),
 * para que un simple `mvn test` no falle ni toque por accidente la base de Neon.
 */
@EnabledIfEnvironmentVariable(named = "DB_URL", matches = ".+")
@SpringBootTest
class MichipanaderiaApplicationTests {

	@Test
	void contextLoads() {
	}

}
