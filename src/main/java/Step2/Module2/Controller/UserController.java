package Step2.Module2.Controller;


import Step2.Module2.DTO.UserCreateDto;
import Step2.Module2.DTO.UserUpdateDto;
import Step2.Module2.DTO.UserViewDto;
import Step2.Module2.HATEOAS_assembler.UserModelAssembler;
import Step2.Module2.Service.EmailProducerService;
import Step2.Module2.Service.UserService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.hateoas.CollectionModel;
import org.springframework.hateoas.EntityModel;
import org.springframework.hateoas.IanaLinkRelations;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;
import java.util.NoSuchElementException;
import java.util.Optional;

import static org.springframework.hateoas.server.mvc.WebMvcLinkBuilder.*;

@RestController
@RequestMapping("/api/users")
@Tag(
        name = "Users API",
        description = "API для класса User")
public class UserController {
    private final EmailProducerService emailProducerService;
    private final UserService userService;
    private final UserModelAssembler assembler;
    private static final Logger log = LoggerFactory.getLogger(UserController.class);

    public UserController(UserService userService, EmailProducerService emailProducerService, UserModelAssembler assembler) {
        this.emailProducerService = emailProducerService;
        this.userService = userService;
        this.assembler = assembler;
        
    }


    //Маппинг поиска пользователей
    @Tag(name = "FIND")
    @Operation(
            summary = "Получить список пользователей",
            description = "Возвращает список пользователей, сохраненных в БД"
    )
    @ApiResponse(responseCode = "200", description = "список найден")
    @GetMapping
    public CollectionModel<EntityModel<UserViewDto>> getUsers() {
        List<EntityModel<UserViewDto>> users = userService.findAll().stream()
                .map(assembler::toModel)
                .toList();

        return CollectionModel.of(users,
                linkTo(methodOn(UserController.class).getUsers()).withSelfRel(),
                linkTo(methodOn(UserController.class).createUser(null)).withRel("create")
        );
    }


    @Tag(name = "FIND")
    @Operation(
            summary = "Query search API",
            description = "Возвращает список пользователей, у которыъ в имени или почте есть переданная строка"
    )
    @ApiResponse(
            responseCode = "200",
            description = "Пользователь(ли) найден(ы)"
    )
    @ApiResponse(
            responseCode = "404",
            description = "Не найдено ни одного пользователя по запросу"
    )
    @GetMapping("/search")
    public CollectionModel<EntityModel<UserViewDto>> searchUsers(@RequestParam(required = false) String query){
        List<EntityModel<UserViewDto>> users = userService.findByNameOrEmailContaining(query).stream()
                .map(assembler::toModel)
                .toList();
        return CollectionModel.of(users,
                linkTo(methodOn(UserController.class).getUsers()).withSelfRel(),
                linkTo(methodOn(UserController.class).createUser(null)).withRel("create")
        );
    }


    @Tag(name = "FIND")
    @Operation(
            summary = "ID search",
            description = "Поиск пользователя по его ID"
    )
    @ApiResponse(
            responseCode = "200",
            description = "Пользователь найден"
    )
    @ApiResponse(
            responseCode = "404",
            description = "Не найдено ни одного пользователя по запросу"
    )
    @ApiResponse(
            responseCode = "400",
            description = "Для поиска передан некорректный ID"
    )
    @GetMapping("/id/{id}")
    public ResponseEntity<EntityModel<UserViewDto>> getUser(@PathVariable Long id) {
        EntityModel<UserViewDto> model = assembler.toModel(userService.findUserById(id));
        return ResponseEntity
                .ok(model);

    }


    @Tag(name = "FIND")
    @Operation(
            summary = "Search by name",
            description = "Поиск пользователя по его имени"
    )
    @ApiResponse(
            responseCode = "200",
            description = "Найдено(ы) совпадение(я)"
    )
    @ApiResponse(
            responseCode = "400",
            description = "Неверно задано имя"
    )
    @ApiResponse(
            responseCode = "404",
            description = "Совпадений в базе нет"
    )
    @GetMapping("/name/{name}")
    public CollectionModel<EntityModel<UserViewDto>> getUsersByName(@PathVariable String name) {
        List<EntityModel<UserViewDto>> users = userService.findUserByName(name).stream()
                .map(assembler::toModel)
                .toList();
        return CollectionModel.of(users,
                linkTo(methodOn(UserController.class).getUsers()).withSelfRel(),
                linkTo(methodOn(UserController.class).createUser(null)).withRel("create")
        );
    }


    @Tag(name = "FIND")
    @Operation(
            summary = "Search by email",
            description = "Найти одного или нескольких пользователей по email"
    )
    @ApiResponse(
            responseCode = "200",
            description = "Найден(ы) пользователь(и)"
    )
    @ApiResponse(
            responseCode = "400",
            description = "Введен некорректный email"
    )
    @ApiResponse(
            responseCode = "404",
            description = "не найдено ни одного пользователя с таким email"
    )
    @GetMapping("/email/{email}")
    public CollectionModel<EntityModel<UserViewDto>> getUsersByEmail(@PathVariable String email) {
        List<EntityModel<UserViewDto>> users = userService.findUserByEmail(email).stream()
                .map(assembler::toModel)
                .toList();
        return CollectionModel.of(users,
                linkTo(methodOn(UserController.class).getUsers()).withSelfRel(),
                linkTo(methodOn(UserController.class).createUser(null)).withRel("create")
        );
    }


    @Tag(name = "FIND")
    @Operation(
            summary = "Search by age",
            description = "Найти одного или нескольких пользователей по возрасту"
    )
    @ApiResponse(
            responseCode = "200",
            description = "Найден(ы) пользователь(и)"
    )
    @ApiResponse(
            responseCode = "400",
            description = "Некорректный возраст"
    )
    @ApiResponse(
            responseCode = "404",
            description = "Не найдено ни одного пользователя с таким возрастом"
    )
    @GetMapping("/age/{age}")
    public CollectionModel<EntityModel<UserViewDto>> getUsersByAge(@PathVariable int age) {
        List<EntityModel<UserViewDto>> users = userService.findUserByAge(age).stream()
                .map(assembler::toModel)
                .toList();
        return CollectionModel.of(users,
                linkTo(methodOn(UserController.class).getUsers()).withSelfRel(),
                linkTo(methodOn(UserController.class).createUser(null)).withRel("create")
        );
    }




    //Маппинг создания пользователей
    @Tag(name = "CREATE")
    @Operation(
            summary = "create new user",
            description = "По введенным данным формируется обьект user и вносится в базу"
    )
    @ApiResponse(
            responseCode = "201",
            description = "Пользователь создан"
    )
    @ApiResponse(
            responseCode = "400",
            description = "Введены нкорректные данные пользователя"
    )
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public ResponseEntity<EntityModel<UserViewDto>> createUser(@RequestBody UserCreateDto userDto){
        UserViewDto createdUserDto = userService.addUser(userDto);
        EntityModel<UserViewDto> model = assembler.toModel(createdUserDto);

        emailProducerService.sendEmailNotification(
                createdUserDto.email(),
                "Ваш аккаунт успешно создан",
                createdUserDto.name() + ", ваш аккаунт был успешно создан"
        );
        return ResponseEntity
                .created(model.getRequiredLink(IanaLinkRelations.SELF).toUri())
                .body(model);
    }

    @Tag(name = "UPDATE")
    @Operation(
            summary = "Update user info",
            description = "Обновить одно или несколько полей User, кроме его id и created_at"
    )
    @ApiResponse(
            responseCode = "200",
            description = "Обновление прошло успешно"
    )
    @ApiResponse(
            responseCode = "400",
            description = "Введены некорректные данные"
    )
    @PutMapping("/id/{id}")
    public ResponseEntity<EntityModel<UserViewDto>> updateUser(@PathVariable Long id, @RequestBody UserCreateDto createDto) {

        UserViewDto existingDto = userService.findUserById(id);

        UserUpdateDto updateDto = new UserUpdateDto(
                id,
                createDto.name(),
                createDto.email(),
                createDto.age(),
                existingDto.created_at()
        );
        EntityModel<UserViewDto> model = assembler.toModel(userService.updateUser(updateDto));
            return ResponseEntity.ok(model);
        }



    @Tag(name = "DELETE")
    @Operation(
            summary = "User delete",
            description = "Удаление юзера по его id"
    )
    @ApiResponse(
            responseCode = "204",
            description = "Удаление прошло успешно"
    )
    @ApiResponse(
            responseCode = "400",
            description = "Введен некорректный ID"
    )
    @ApiResponse(
            responseCode = "404",
            description = "Пользователь с таким ID не найден"
    )
    @DeleteMapping("/id/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public ResponseEntity<Void> deleteUser(@PathVariable Long id) {
        UserViewDto dto = userService.findUserById(id);
        if (userService.removeUserById(id)) {
            emailProducerService.sendEmailNotification(
                    dto.email(),
                    "Удаление аккаунта",
                    dto.name() + ", Ваш аккаунт был удален."
            );
        }
        return ResponseEntity.noContent().build();
    }


    //обработка ошибок
    @ExceptionHandler(NoSuchElementException.class)
    public ResponseEntity<Map<String, String>> handleNotFound(NoSuchElementException ex) {
        return ResponseEntity
                .status(HttpStatus.NOT_FOUND)
                .body(Map.of("error", ex.getMessage()));
    }

    @ResponseStatus(HttpStatus.NOT_FOUND)
    public static class NotFoundException extends NoSuchElementException {}


    @ExceptionHandler(IllegalArgumentException.class)
    public ResponseEntity<Map<String, String>> badRequest(IllegalArgumentException ex) {
        return ResponseEntity
                .status(HttpStatus.BAD_REQUEST)
                .body(Map.of("Bad request", ex.getMessage()));
    }

    @ResponseStatus(HttpStatus.BAD_REQUEST)
    public static class BadRequestException extends IllegalArgumentException {}


}
