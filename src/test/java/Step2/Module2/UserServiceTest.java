package Step2.Module2;

import Step2.Module2.Controller.UserController;
import Step2.Module2.Controller.UserController.BadRequestException;
import Step2.Module2.DTO.UserCreateDto;
import Step2.Module2.DTO.UserUpdateDto;
import Step2.Module2.DTO.UserViewDto;
import Step2.Module2.Models.OutboxEvent;
import Step2.Module2.Models.User;
import Step2.Module2.Repository.OutboxRepository;
import Step2.Module2.Repository.UserRepository;
import Step2.Module2.Service.UserService;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.*;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.web.client.RestClient;
import tools.jackson.databind.ObjectMapper;
import tools.jackson.databind.json.JsonMapper;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
@ActiveProfiles("test")
public class UserServiceTest {

    @Mock
    private UserRepository userRepository;

    @Mock
    private OutboxRepository outboxRepository;

    @Mock
    private RestClient restClient;

    // 1. Создаем реальный ObjectMapper (Jackson 3)
    private final ObjectMapper objectMapper = JsonMapper.builder().build();


    private UserService userService;

    @BeforeEach
    void setUp() {
        // 2. Создаем мок билдера для RestClient
        RestClient.Builder builder = mock(RestClient.Builder.class, RETURNS_SELF);
        when(builder.build()).thenReturn(restClient);

        // 3. ВРУЧНУЮ создаем сервис и передаем ВСЕ зависимости
        // (Убедитесь, что порядок аргументов совпадает с конструктором в UserService!)
        userService = new UserService(
                userRepository,
                builder,
                outboxRepository,
                objectMapper
        );
    }

    @Test
    void add_ShouldCreateAndReturnDto() {

        // 1. Готовим входные данные
        UserCreateDto dto = new UserCreateDto("Иван", "ivan@test.com", 25);

        // 2. Готовим ответ от репозитория (чтобы savedUser не был null)
        User mockUser = new User();
        mockUser.setId(1L);
        mockUser.setName("Иван");
        mockUser.setEmail("ivan@test.com");
        mockUser.setAge(26);

        when(userRepository.save(any(User.class))).thenReturn(mockUser);

        // 3. Вызываем сервис
        UserViewDto result = userService.addUser(dto);

        // 4. Проверяем
        assertNotNull(result);
        assertEquals("Иван", result.name());

        // Проверяем, что в Outbox упало событие
        verify(outboxRepository, times(1)).save(any(OutboxEvent.class));

        }

    @Test
    void add_emptyName_ReturnEmptyOptional() {
        //Подготовка данных
        UserCreateDto newUserDto = new UserCreateDto("", "ivan@example.com", 26);


        //Проверка
        Assertions.assertThrows(UserController.BadRequestException.class, () -> {
            userService.addUser(newUserDto);
        });
        Mockito.verifyNoInteractions(userRepository);

    }

    @Test
    void add_emptyEmail_ReturnEmptyOptional() {
        //Подготовка данных
        UserCreateDto newUserDto = new UserCreateDto("Ivan", "", 26);

        //Проверка
        Assertions.assertThrows(UserController.BadRequestException.class, () -> {
            userService.addUser(newUserDto);
        });
        Mockito.verifyNoInteractions(userRepository);
    }

    @Test
    void add_incorrectEmail_ReturnEmptyOptional() {
        //Подготовка данных
        UserCreateDto newUserDto = new UserCreateDto("Ivan", "ivanexample.com", 26);

        //Проверка
        Assertions.assertThrows(UserController.BadRequestException.class, () -> {
            userService.addUser(newUserDto);
        });
        Mockito.verifyNoInteractions(userRepository);
    }

    @Test
    void add_incorrectAge_ReturnEmptyOptional() {
        //Подготовка данных
        UserCreateDto newUserDto = new UserCreateDto("Ivan", "ivanexample.com", -1);

        //Проверка
        Assertions.assertThrows(UserController.BadRequestException.class, () -> {
            userService.addUser(newUserDto);
        });
        Mockito.verifyNoInteractions(userRepository);
    }


    @Test
    void update_UpdateNameReturnNewDto() {
        //setUp
        User existingUser = new User();
        existingUser.setId(1L);
        existingUser.setName("Ivan");
        existingUser.setAge(26);
        existingUser.setEmail("Ivan@example.com");
        UserViewDto oldUserDto = UserViewDto.fromEntity(existingUser);

        User expectedUser = new User(existingUser);
        expectedUser.setName("Alex");
        UserViewDto newUserDto = UserViewDto.fromEntity(expectedUser);

        //Mock
        when(userRepository.findById(existingUser.getId())).thenReturn(Optional.of(existingUser));
        when(userRepository.save(existingUser)).thenAnswer(invocation -> invocation.getArgument(0));

        //Обновляем пользователя
        UserViewDto savedDto = userService.updateUser(new UserUpdateDto(
                existingUser.getId(),
                "Alex",
                existingUser.getEmail(),
                existingUser.getAge(),
                existingUser.getCreated_at()
        ));

        //проверка значений
        assertEquals(newUserDto, savedDto);
        Assertions.assertNotEquals(oldUserDto, savedDto);

    }

    @Test
    void update_UpdateEmailReturnNewDto() {
        //setUp
        User existingUser = new User();
        existingUser.setId(1L);
        existingUser.setName("Ivan");
        existingUser.setAge(26);
        existingUser.setEmail("Ivan@example.com");
        UserViewDto oldUserDto = UserViewDto.fromEntity(existingUser);

        User expectedUser = new User(existingUser);
        expectedUser.setEmail("Alex@email.com");
        UserViewDto newUserDto = UserViewDto.fromEntity(expectedUser);

        //Mock
        when(userRepository.findById(existingUser.getId())).thenReturn(Optional.of(existingUser));
        when(userRepository.save(existingUser)).thenAnswer(invocation -> invocation.getArgument(0));

        //Обновляем пользователя
        UserViewDto savedDto = userService.updateUser(new UserUpdateDto(
                existingUser.getId(),
                existingUser.getName(),
                "Alex@email.com",
                existingUser.getAge(),
                existingUser.getCreated_at()
        ));

        //проверка значений
        assertEquals(newUserDto, savedDto);
        Assertions.assertNotEquals(oldUserDto, savedDto);

    }

    @Test
    void update_EmptyNameException() {
        //setUp
        User existingUser = new User();
        existingUser.setId(1L);
        existingUser.setName("Ivan");
        existingUser.setAge(26);
        existingUser.setEmail("Ivan@example.com");

        //проверка значений
        Assertions.assertThrows(BadRequestException.class, () -> {
            userService.updateUser(new UserUpdateDto(
                    existingUser.getId(),
                    "",
                    existingUser.getEmail(),
                    existingUser.getAge(),
                    existingUser.getCreated_at()
            ));
        });
        Mockito.verifyNoInteractions(userRepository);

    }

    @Test
    void update_EmptyEmailException() {
        //setUp
        User existingUser = new User();
        existingUser.setId(1L);
        existingUser.setName("Ivan");
        existingUser.setAge(26);
        existingUser.setEmail("Ivan@example.com");


        //проверка значений
        Assertions.assertThrows(BadRequestException.class, () -> {
            userService.updateUser(new UserUpdateDto(
                    existingUser.getId(),
                    existingUser.getName(),
                    "",
                    existingUser.getAge(),
                    existingUser.getCreated_at()
            ));
        });
        Mockito.verifyNoInteractions(userRepository);

    }

    @Test
    void update_InvalidEmailException() {
        //setUp
        User existingUser = new User();
        existingUser.setId(1L);
        existingUser.setName("Ivan");
        existingUser.setAge(26);
        existingUser.setEmail("Ivan@example.com");

        //проверка значений
        Assertions.assertThrows(BadRequestException.class, () -> {
            userService.updateUser(new UserUpdateDto(
                    existingUser.getId(),
                    existingUser.getName(),
                    "Ivanexample.com",
                    existingUser.getAge(),
                    existingUser.getCreated_at()
            ));
        });
        Mockito.verifyNoInteractions(userRepository);

    }

    @Test
    void update_InvalidAgeException() {
        //setUp
        User existingUser = new User();
        existingUser.setId(1L);
        existingUser.setName("Ivan");
        existingUser.setAge(26);
        existingUser.setEmail("Ivan@example.com");

        //проверка значений
        Assertions.assertThrows(BadRequestException.class, () -> {
            userService.updateUser(new UserUpdateDto(
                    existingUser.getId(),
                    existingUser.getName(),
                    existingUser.getEmail(),
                    -1,
                    existingUser.getCreated_at()
            ));
        });
        Mockito.verifyNoInteractions(userRepository);
    }

    @Test
    void find_findAll () {
        //setup
        User user1 = new User();
        user1.setId(1L);
        user1.setName("Ivan");
        user1.setEmail("Ivan@example.com");
        user1.setAge(26);

        User user2 = new User();
        user2.setId(2L);
        user2.setName("Alex");
        user2.setEmail("Alex@example.com");
        user2.setAge(19);

        List<UserViewDto> expectedList = List.of(UserViewDto.fromEntity(user1), UserViewDto.fromEntity(user2));

        //Mock
        when(userRepository.findAll()).thenReturn(List.of(user1, user2));

        //Assert
        List<UserViewDto> finalResult = userService.findAll();
        assertEquals(expectedList, finalResult);
    }

    @Test
    void find_findByName() {
        //setup
        User user1 = new User();
        user1.setId(1L);
        user1.setName("Ivan");
        user1.setEmail("Ivan@example.com");
        user1.setAge(26);

        User user2 = new User();
        user2.setId(2L);
        user2.setName("Ivan");
        user2.setEmail("Alex@example.com");
        user2.setAge(19);

        List<UserViewDto> expectedList = List.of(UserViewDto.fromEntity(user1), UserViewDto.fromEntity(user2));

        //Mock
        when(userRepository.findByName("Ivan")).thenReturn(List.of(user1, user2));

        //Assert
        List<UserViewDto> finalResult = userService.findUserByName("Ivan");
        assertEquals(expectedList, finalResult);
    }

    @Test
    void find_InvalidNameException() {
        //Assert
        Assertions.assertThrows(BadRequestException.class, () -> {
            userService.findUserByName("");
        });
        Mockito.verifyNoInteractions(userRepository);
    }

    @Test
    void find_findById() {
        //setup
        User user1 = new User();
        user1.setId(1L);
        user1.setName("Ivan");
        user1.setEmail("Ivan@example.com");
        user1.setAge(26);

        UserViewDto expectedUser = UserViewDto.fromEntity(user1);


        //Mock
        when(userRepository.findById(1L)).thenReturn(Optional.of(user1));

        //Assert
        UserViewDto finalResult = userService.findUserById(1L);
        assertEquals(expectedUser, finalResult);
    }

    @Test
    void find_InvalidIdException() {
        //Assert
        Assertions.assertThrows(BadRequestException.class, () -> {
            userService.removeUserById(-1L);
        });
        Mockito.verifyNoInteractions(userRepository);
    }


    @Test
    void find_findByEmail() {
        //setup
        User user1 = new User();
        user1.setId(1L);
        user1.setName("Ivan");
        user1.setEmail("Alex@example.com");
        user1.setAge(26);

        User user2 = new User();
        user2.setId(2L);
        user2.setName("Ivan");
        user2.setEmail("Alex@example.com");
        user2.setAge(19);

        List<UserViewDto> expectedList = List.of(UserViewDto.fromEntity(user1), UserViewDto.fromEntity(user2));


        //Mock
        when(userRepository.findByEmail("Alex@example.com")).thenReturn(List.of(user1, user2));

        //Assert
        List<UserViewDto> finalResult = userService.findUserByEmail("Alex@example.com");
        assertEquals(expectedList, finalResult);
    }

    @Test
    void find_InvalidEmailException() {
        //Assert
        Assertions.assertThrows(BadRequestException.class, () -> {
            userService.findUserByEmail("");
        });
        Mockito.verifyNoInteractions(userRepository);
    }

    @Test
    void find_IncorrectEmailException() {
        //Assert
        Assertions.assertThrows(BadRequestException.class, () -> {
            userService.findUserByEmail("ivanexample.com");
        });
        Mockito.verifyNoInteractions(userRepository);
    }

    @Test
    void find_findByAge() {
        //setup
        User user1 = new User();
        user1.setId(1L);
        user1.setName("Ivan");
        user1.setEmail("Ivan@example.com");
        user1.setAge(26);

        User user2 = new User();
        user2.setId(2L);
        user2.setName("Alex");
        user2.setEmail("Alex@example.com");
        user2.setAge(26);

        List<UserViewDto> expectedList = List.of(UserViewDto.fromEntity(user1), UserViewDto.fromEntity(user2));


        //Mock
        when(userRepository.findByAge(26)).thenReturn(List.of(user1, user2));

        //Assert
        List<UserViewDto> finalResult = userService.findUserByAge(26);
        assertEquals(expectedList, finalResult);
    }

    @Test
    void find_InvalidAgeException() {
        //Assert
        Assertions.assertThrows(BadRequestException.class, () -> {
           userService.findUserByAge(0);
        });
        Mockito.verifyNoInteractions(userRepository);
    }

    @Test
    void remove_InvalidIdException() {
        //Assert
        Assertions.assertThrows(BadRequestException.class, () -> {
            userService.removeUserById(0L);
        });
        Mockito.verifyNoInteractions(userRepository);
    }

    @Test
    void remove_NullPointerException() {
        //Assert
        Assertions.assertThrows(BadRequestException.class, () -> {
            userService.removeUserById(null);
        });
        Mockito.verifyNoInteractions(userRepository);
    }

}
