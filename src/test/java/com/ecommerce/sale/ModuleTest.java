package com.ecommerce.sale;

import org.junit.jupiter.api.Test;
import org.springframework.modulith.core.ApplicationModules;

class ModuleTest {

	@Test
	void name() {
		var applicationModule = ApplicationModules.of(FlashSaleApplication.class);

		applicationModule.verify();
	}
}
