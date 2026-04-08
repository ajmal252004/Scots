package com.scots.controller;

import com.scots.service.UserService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/departments")
public class DepartmentController {

    @GetMapping
    public List<String> getDepartments() {
        return UserService.DEPARTMENTS;
    }
}
