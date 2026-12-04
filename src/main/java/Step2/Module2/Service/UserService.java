package Step2.Module2.Service;

import Step2.Module2.Controller.UserController;
import Step2.Module2.DTO.UserCreateDto;
import Step2.Module2.DTO.UserUpdateDto;
import Step2.Module2.DTO.UserViewDto;
import Step2.Module2.Models.User;
import Step2.Module2.Repository.UserRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

@Service
@Transactional(readOnly = true)
public class UserService {

    private final UserRepository userRepository;
    private static final Logger log = LoggerFactory.getLogger(UserService.class);


    public UserService(UserRepository userRepository) {
        this.userRepository = userRepository;
    }


    @Transactional
    public UserViewDto addUser(UserCreateDto dto) {
        if (dto.name().isEmpty()) {
            throw new UserController.BadRequestException();
        } else if (dto.age() != null && dto.age() < 1) {
            throw new UserController.BadRequestException();
        } else if (dto.email().isEmpty() || !dto.email().contains("@")) {
            throw new UserController.BadRequestException();
        } else {
            User savedUser = userRepository.save(dto.toEntity());
            return UserViewDto.fromEntity(savedUser);
        }

    }

    @Transactional
    public UserViewDto updateUser (UserUpdateDto dto) {

        if (dto.name()!=null && dto.name().isEmpty()) {
            throw new UserController.BadRequestException();
        } else if (dto.age() < 0) {
            throw new UserController.BadRequestException();
        } else if (dto.email().isEmpty() || !dto.email().contains("@")) {
            throw new UserController.BadRequestException();
        } else {
            Optional<User> existingUser = userRepository.findById(dto.id());
            if (existingUser.isPresent()) {
                dto.applyTo(existingUser.get());
                return UserViewDto.fromEntity(userRepository.save(existingUser.get()));
            } else {
                throw new UserController.NotFoundException();
            }
        }
    }

    @Transactional
    public boolean removeUserById(Long id) {
        if (id != null && id > 0){
            Optional<User> user = userRepository.findById(id);
            if (user.isPresent()) {
                userRepository.deleteById(id);
                return true;
            } else {
                throw new UserController.NotFoundException();
            }
        } else {
            throw new UserController.BadRequestException();
        }
    }

    public List<UserViewDto> findAll() throws UserController.NotFoundException {
        return userRepository.findAll().stream().map(UserViewDto::fromEntity).toList();
    }

    public UserViewDto findUserById(Long id) {
        if (id > 0) {
            Optional<User> foundUser = userRepository.findById(id);
            if (foundUser.isPresent()) {
                return UserViewDto.fromEntity(foundUser.get());
            } else throw new UserController.NotFoundException();
        } else throw new UserController.BadRequestException();

    }

    public List<UserViewDto> findUserByName(String name) {
        if (name.isEmpty()) {
            log.warn("name is empty");
            throw new UserController.BadRequestException();
        } else {
            List<UserViewDto> responseList = userRepository.findByName(name).stream().map(UserViewDto::fromEntity).toList();
            if (responseList.isEmpty()) {
                throw new UserController.NotFoundException();
            } else {
                return responseList;
            }
        }
    }

    public List<UserViewDto> findByNameOrEmailContaining(String str) throws UserController.NotFoundException {
        if (str != null && !str.isEmpty()) {
            List<UserViewDto> responseList = userRepository.findByNameOrEmailContaining(str).stream().map(UserViewDto::fromEntity).toList();
            if (!responseList.isEmpty()) {
                return responseList;
            } else {
                throw new UserController.NotFoundException();
            }
        } else {
            return findAll();
        }
    }

    public List<UserViewDto> findUserByEmail(String email) {
        if (email.isEmpty() || !email.contains("@")) {
            log.warn("email is incorrect");
            throw new UserController.BadRequestException();
        } else return userRepository.findByEmail(email).stream().map(UserViewDto::fromEntity).toList();
    }

    public List<UserViewDto> findUserByAge(int age) {
        if (age < 1) {
            log.warn("Age is incorrect");
            throw new UserController.BadRequestException();
        } else return userRepository.findByAge(age).stream().map(UserViewDto::fromEntity).toList();
    }

}
