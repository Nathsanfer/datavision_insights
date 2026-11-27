package com.cti.backend_java.controllers;

import com.cti.backend_java.config.ApiException;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpStatus;

import static org.junit.jupiter.api.Assertions.assertEquals;

class ErroHandlerTest {

    @Test
    void preservesApiExceptionStatusAndMessage() {
        var response = new ErroHandler().tratarErroApi(
                new ApiException(HttpStatus.BAD_GATEWAY, "O serviço Python respondeu 401."));

        assertEquals(HttpStatus.BAD_GATEWAY, response.getStatusCode());
        assertEquals("O serviço Python respondeu 401.", response.getBody().get("message"));
    }
}
