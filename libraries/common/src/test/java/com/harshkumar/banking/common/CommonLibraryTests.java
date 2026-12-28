package com.harshkumar.banking.common;

import com.harshkumar.banking.common.dto.ErrorResponseDto;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpStatus;

import java.time.LocalDateTime;

import static org.junit.jupiter.api.Assertions.assertEquals;

/**
 * Unit tests for the shared common library.
 *
 * This module is a reusable library, not a standalone Spring Boot application,
 * so its tests should not attempt to start an application context.
 */
class CommonLibraryTests {

    @Test
    void errorResponseDtoStoresProvidedValues() {
        LocalDateTime errorTime = LocalDateTime.now();
        ErrorResponseDto response = new ErrorResponseDto(
                "/api/accounts",
                HttpStatus.NOT_FOUND,
                "Account not found",
                errorTime
        );

        assertEquals("/api/accounts", response.getApiPath());
        assertEquals(HttpStatus.NOT_FOUND, response.getErrorCode());
        assertEquals("Account not found", response.getErrorMessage());
        assertEquals(errorTime, response.getErrorTime());
    }
}
