package com.safa.monitoring.controller;

import com.safa.monitoring.dto.UserDto;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/users")
public class UserController {


    @GetMapping
    public ResponseEntity<UserDto> getUser(){

        return ResponseEntity.ok(new UserDto("23456","Saddam","Bangalore"));
    }
}
