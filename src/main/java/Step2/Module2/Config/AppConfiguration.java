package Step2.Module2.Config;

import Step2.Module2.Models.User;
import Step2.Module2.Readers.UserReader;
import Step2.Module2.Service.UserService;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class AppConfiguration {

    @Bean ("user")
    public User User () {
        return new User();
    }

    @Bean ("userReader")
    public UserReader UserReader() {
        return new UserReader();
    }

}
