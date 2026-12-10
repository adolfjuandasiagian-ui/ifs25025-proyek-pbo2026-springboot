package com.cekdulu.framework.api;

import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.api.Test;
import org.springframework.http.HttpStatus;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.mock.http.MockHttpInputMessage;

import com.cekdulu.domain.exception.AuthorizationException;
import com.cekdulu.domain.exception.EntityNotFoundException;
import com.cekdulu.domain.exception.ValidationException;

class ApiExceptionHandlerTest {
    private final ApiExceptionHandler handler = new ApiExceptionHandler();

    @Test
    void memetakanExceptionDomainKeStatusHttp() {
        var notFound = handler.handleNotFound(new EntityNotFoundException("tidak ada"));
        var forbidden = handler.handleAuthorization(new AuthorizationException("dilarang"));
        var badRequest = handler.handleDomainValidation(new ValidationException("input salah"));

        assertEquals(HttpStatus.NOT_FOUND, notFound.getStatusCode());
        assertEquals("tidak ada", notFound.getBody().error());
        assertEquals(HttpStatus.FORBIDDEN, forbidden.getStatusCode());
        assertEquals("dilarang", forbidden.getBody().error());
        assertEquals(HttpStatus.BAD_REQUEST, badRequest.getStatusCode());
        assertEquals("input salah", badRequest.getBody().error());
    }

    @Test
    void memetakanRequestYangTidakDapatDibacaKeBadRequest() {
        var response = handler.handleUnreadableRequest(
                new HttpMessageNotReadableException(
                        "invalid json", new MockHttpInputMessage(new byte[0])));

        assertEquals(HttpStatus.BAD_REQUEST, response.getStatusCode());
        assertEquals("Format request tidak valid", response.getBody().error());
    }
}
