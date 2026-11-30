package com.hemobit.hemobit;

import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;

@SpringBootTest(properties = {
    "management.opentelemetry.enabled=false",
    "management.opentelemetry.map-environment-variables=false"
})
class HemobitApplicationTests {

    @Test
    void contextLoads() {
    }

}