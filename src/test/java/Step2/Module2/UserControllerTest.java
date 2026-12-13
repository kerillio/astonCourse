package Step2.Module2;


import Step2.Module2.HATEOAS_assembler.UserModelAssembler;
import Step2.Module2.Controller.UserController;
import Step2.Module2.DTO.UserCreateDto;
import Step2.Module2.DTO.UserUpdateDto;
import Step2.Module2.DTO.UserViewDto;
import Step2.Module2.Models.User;
import Step2.Module2.Repository.UserRepository;
import Step2.Module2.Service.EmailProducerService;
import Step2.Module2.Service.UserService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.autoconfigure.ImportAutoConfiguration;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.TestPropertySource;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import tools.jackson.databind.ObjectMapper;

import java.util.List;
import java.util.Optional;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(controllers = UserController.class,
        properties = "spring.config.import=")
@Import(UserModelAssembler.class)
@ActiveProfiles("test")
@TestPropertySource(properties = {
        // 1. Насильно очищаем импорт конфигов
        "spring.config.import=",
        // 2. Отключаем сам клиент
        "spring.cloud.config.enabled=false",
        // 3. Говорим Spring Boot не искать Config Server
        "spring.cloud.config.import-check.enabled=false"
})
@ImportAutoConfiguration(exclude = {
        org.springframework.cloud.config.client.ConfigClientAutoConfiguration.class
})
public class UserControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @MockitoBean
    UserRepository userRepository;

    @MockitoBean
    private UserService userService;

    @MockitoBean
    private EmailProducerService emailProducerService;

    @Test
    void shouldReturnListOfUsers() throws Exception{
        //1. Задаем поведение
        User user1 = new User("kirill", "kirill@mail.ru", 26);
        user1.setId(1L);
        User user2 = new User("anna", "anna@mail.ru", 26);
        user2.setId(2L);

        when(userService.findAll()).thenReturn(List.of(UserViewDto.fromEntity(user1), UserViewDto.fromEntity(user2)));

        //2. Выполняем GET /api/users, проверяем структуру + JSON
        mockMvc.perform(get("/api/users"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$._embedded.users.length()").value(2))
                .andExpect(jsonPath("$._embedded.users[0].name").value("kirill"))
                .andExpect(jsonPath("$._embedded.users[1].email").value("anna@mail.ru"));
    }

    @Test
    void shouldSearchUserByName() throws Exception{
        User user1 = new User("kirill", "kirill@mail.ru", 26);
        user1.setId(1L);

        when(userService.findUserByName(user1.getName())).thenReturn(List.of(UserViewDto.fromEntity(user1)));

        mockMvc.perform(get("/api/users/name/kirill"))
                .andExpect((status().isOk()))
                .andExpect(jsonPath("$._embedded.users.length()").value(1))
                .andExpect(jsonPath("$._embedded.users[0].name").value("kirill"));
    }

    @Test
    void shouldCreateUserAndReturn201() throws Exception{
        User request = new User("kirill", "kirill@mail.ru", 26);
        request.setId(1L);
        User saved = new User("kirill", "kirill@mail.ru", 26);
        saved.setId(1L);
        UserViewDto savedDto = UserViewDto.fromEntity(saved);

        when(userService.addUser(any(UserCreateDto.class))).thenReturn(savedDto);

        mockMvc.perform(post("/api/users")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.name").value("kirill"));
    }

    @Test
    void shouldUpdateUserAndReturn200() throws Exception {
        User user = new User("kirill", "kirill@mail.ru", 26);
        user.setId(1L);
        UserViewDto responseDto = UserViewDto.fromEntity(user);

        when(userService.findUserById(any(Long.class))).thenReturn(responseDto);
        when(userService.updateUser(any(UserUpdateDto.class))).thenReturn(responseDto);

        mockMvc.perform(put("/api/users/id/1")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(responseDto)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.name").value("kirill"));
    }

    @Test
    void shouldDeleteUserAndReturn204NoContent() throws Exception {
        User testUser = new User();
        testUser.setId(1L);
        testUser.setName("1");
        testUser.setEmail("1@1");
        testUser.setAge(1);

        when(userRepository.findById(1L)).thenReturn(Optional.of(testUser));
        when(userService.removeUserById(1L)).thenReturn(true);

        mockMvc.perform(delete("/api/users/id/{id}", 1L))
                .andExpect(status().isNoContent());

        verify(userService).removeUserById(1L);
    }

    @Test
    void shouldReturn404WhenUserIsNotFound() throws Exception {
        when(userService.findUserById(999L)).thenThrow(new UserController.NotFoundException());

        mockMvc.perform(get("/api/users/id/{id}", 999L))
                .andExpect(status().isNotFound());
    }

}
