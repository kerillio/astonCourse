package Step2.Module2.HATEOAS_assembler;

import Step2.Module2.Controller.UserController;
import Step2.Module2.DTO.UserViewDto;
import org.springframework.hateoas.EntityModel;
import org.springframework.hateoas.server.RepresentationModelAssembler;
import org.springframework.stereotype.Component;

import static org.springframework.hateoas.server.mvc.WebMvcLinkBuilder.*;

@Component
public class UserModelAssembler implements RepresentationModelAssembler<UserViewDto, EntityModel<UserViewDto>> {
    @Override
    public EntityModel<UserViewDto> toModel(UserViewDto entity) {
        EntityModel<UserViewDto> model = EntityModel.of(entity,
                //1. Ссылка на самого пользователя через id
                linkTo(methodOn(UserController.class).getUser(entity.id())).withSelfRel(),

                //2. Действия над пользователем: PUT и DELETE
                linkTo(methodOn(UserController.class).updateUser(entity.id(), null)).withRel("update"),
                linkTo(methodOn(UserController.class).deleteUser(entity.id())).withRel("delete"),

                //3. навигация ко всем пользователям: GET /api/users
                linkTo(methodOn(UserController.class).getUsers()).withRel("all-users")

        );

        return model;
    }
}
