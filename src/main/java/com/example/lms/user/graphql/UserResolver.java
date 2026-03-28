package com.example.lms.user.graphql;

import com.example.lms.user.dto.UserDto;
import com.example.lms.user.enums.Role;
import com.example.lms.user.service.UserService;
import lombok.RequiredArgsConstructor;
import org.springframework.graphql.data.method.annotation.Argument;
import org.springframework.graphql.data.method.annotation.MutationMapping;
import org.springframework.graphql.data.method.annotation.QueryMapping;
import org.springframework.stereotype.Controller;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.Authentication;

import java.util.List;
import java.util.UUID;

@Controller
@RequiredArgsConstructor
public class UserResolver {

    private final UserService userService;

    @QueryMapping
    public List<UserDto> getAllUsers() {
        return userService.getAllUsers();
    }

    @QueryMapping
    public UserDto me() {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        if (auth == null || !auth.isAuthenticated() || auth.getPrincipal().equals("anonymousUser")) {
            return null; // Or throw an exception for unauthorized access
        }
        com.example.lms.user.entity.User currentUser = (com.example.lms.user.entity.User) auth.getPrincipal();
        return userService.getUserById(currentUser.getId());
    }

    @QueryMapping
    public UserDto getUserById(@Argument UUID id) {
        return userService.getUserById(id);
    }

}
