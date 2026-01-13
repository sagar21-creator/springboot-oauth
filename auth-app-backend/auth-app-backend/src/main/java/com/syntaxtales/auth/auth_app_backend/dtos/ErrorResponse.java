package com.syntaxtales.auth.auth_app_backend.dtos;

import lombok.AllArgsConstructor;
import lombok.Data;
import org.springframework.http.HttpStatus;
@Data
@AllArgsConstructor
public class ErrorResponse {

    String message;
    HttpStatus status;


}
