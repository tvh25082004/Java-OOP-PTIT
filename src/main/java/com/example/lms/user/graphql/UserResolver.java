package com.example.lms.user.graphql;

import com.example.lms.user.dto.UserDto;
import com.example.lms.user.enums.Role;
import com.example.lms.user.service.UserService;
import lombok.RequiredArgsConstructor;
import org.springframework.graphql.data.method.annotation.Argument;
import org.springframework.graphql.data.method.annotation.MutationMapping;
import org.springframework.graphql.data.method.annotation.QueryMapping;
import org.springframework.stereotype.Controller;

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
    public UserDto getUserById(@Argument UUID id) {
        return userService.getUserById(id);
    }

    @MutationMapping
    public UserDto createUser(
            @Argument String username,
            @Argument String email,
            @Argument String password,
            @Argument Role role) {
        return userService.createUser(username, email, password, role);
    }

    @MutationMapping
    public UserDto updateUser(
            @Argument UUID id,
            @Argument String username,
            @Argument String email,
            @Argument Role role) {
        return userService.updateUser(id, username, email, role);
    }

    @MutationMapping
    public Boolean deleteUser(@Argument UUID id) {
        return userService.deleteUser(id);
    }
}
