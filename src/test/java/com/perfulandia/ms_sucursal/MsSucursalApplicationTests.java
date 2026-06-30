package com.perfulandia.ms_sucursal;

import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;

@SpringBootTest
@ActiveProfiles("test")
class MsSucursalApplicationTests {

	@Test
	void contextLoads() {
	}

	@Test
    void mainEjecutaAplicacion() {
        MsSucursalApplication.main(new String[] {});
    }

}
