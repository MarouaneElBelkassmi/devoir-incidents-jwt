package com.elbelkassmi.incidents.controller;

import com.elbelkassmi.incidents.dto.UserDtos.Statistics;
import com.elbelkassmi.incidents.dto.UserDtos.UserResponse;
import com.elbelkassmi.incidents.service.AdminService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/admin")
@PreAuthorize("hasRole('ADMIN')")
@RequiredArgsConstructor
public class AdminController {

    private final AdminService adminService;

    @GetMapping("/users")
    public List<UserResponse> users() {
        return adminService.listUsers();
    }

    @PutMapping("/users/{id}/enable")
    public UserResponse enable(@PathVariable Long id) {
        return adminService.setEnabled(id, true);
    }

    @PutMapping("/users/{id}/disable")
    public UserResponse disable(@PathVariable Long id) {
        return adminService.setEnabled(id, false);
    }

    @GetMapping("/statistics")
    public Statistics statistics() {
        return adminService.statistics();
    }
}
