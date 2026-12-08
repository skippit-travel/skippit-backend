package com.skippit.rest.user;

import com.skippit.security.model.AuthUser;
import com.skippit.security.utils.CurrentUser;
import com.skippit.dto.UserDto;
import com.skippit.model.user.User;
import com.skippit.service.product.crew.CrewService;
import com.skippit.service.user.UserService;
import com.skippit.transform.TransformUser;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.stream.StreamSupport;

@RestController
@RequestMapping(value = "/api/users")
public class UserRest {
    private final UserService userService;
    private final CrewService crewService;

    public UserRest(UserService userService, CrewService crewService) {
        this.userService = userService;
        this.crewService = crewService;
    }

    @GetMapping
    public ResponseEntity<Object> get() {
        Iterable<User> users = userService.findAll();
        List<UserDto> userDtos = StreamSupport.stream(users.spliterator(), false)
                .map(TransformUser::toDto)
                .toList();
        return ResponseEntity.ok(userDtos);
    }

    @DeleteMapping
    public ResponseEntity<Object> delete(@CurrentUser AuthUser user) {
        crewService.deleteAllForUser(user.getId());
        userService.delete(user.getId());
        return ResponseEntity.ok("");
    }
}
