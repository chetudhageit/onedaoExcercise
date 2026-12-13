package com.onedao.exercise.controller;

import com.onedao.exercise.dto.DashboardResponse;
import com.onedao.exercise.dto.UserResponse;
import com.onedao.exercise.repository.ProductRepository;
import com.onedao.exercise.service.AuthService;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api")
public class UserController {
    private final AuthService auth;
    private final ProductRepository products;

    public UserController(AuthService auth, ProductRepository products) {
        this.auth = auth;
        this.products = products;
    }

    @GetMapping("/users/me")
    public UserResponse me(Authentication a) {
        return UserResponse.from(auth.currentUser(a.getName()));
    }

    @GetMapping("/dashboard")
    public DashboardResponse dashboard(Authentication a) {
        return new DashboardResponse(UserResponse.from(auth.currentUser(a.getName())),
                products.count(), products.countByCreatedBy(a.getName()),
                products.totalStock(), products.inventoryValue());
    }
}
