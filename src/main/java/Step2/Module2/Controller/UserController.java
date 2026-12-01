package Step2.Module2.Controller;


import Step2.Module2.DTO.UserCreateDto;
import Step2.Module2.DTO.UserUpdateDto;
import Step2.Module2.DTO.UserViewDto;
import Step2.Module2.Models.User;
import Step2.Module2.Service.UserService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;
import java.util.Optional;

@RestController
@RequestMapping("/api/users")
public class UserController {
    private final UserService userService;

    public UserController(UserService userService) {
        this.userService = userService;
    }


    //Маппинг поиска пользователей
    @GetMapping
    public List<UserViewDto> getUsers() {
        return userService.findAll();
    }

    @GetMapping("/id/{id}")
    public UserViewDto getUser(@PathVariable Long id) {
        return userService.findUserById(id);
    }

    @GetMapping("/name/{name}")
    public List<UserViewDto> getUsersByName(@PathVariable String name) {
        return userService.findUserByName(name);
    }

    @GetMapping("/email/{email}")
    public List<UserViewDto> getUsersByEmail(@PathVariable String email) {
        return userService.findUserByEmail(email);
    }

    @GetMapping("/age/{age}")
    public List<UserViewDto> getUsersByAge(@PathVariable int age) {
        return userService.findUserByAge(age);
    }


    //Маппинг создания пользователей
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public Optional<UserViewDto> createUser(@RequestBody UserCreateDto userDto){
        return userService.addUser(userDto);
    }

    @PutMapping("/id/{id}")
    public Optional<UserViewDto> updateUser(@PathVariable Long id, UserUpdateDto updateDto) {
        return userService.updateUser(updateDto);
    }

    @DeleteMapping("/id/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deleteUser(@PathVariable Long id) {
        userService.removeUserById(id);
    }


    //обработка ошибок
    @ExceptionHandler(IllegalArgumentException.class)
    public ResponseEntity<Map<String, String>> handleNotFound(IllegalArgumentException ex) {
        return ResponseEntity
                .status(HttpStatus.NOT_FOUND)
                .body(Map.of("error", ex.getMessage()));
    }
}
