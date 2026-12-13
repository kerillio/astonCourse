package Step2.Module2.Config;

import Step2.Module2.Models.User;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class AppConfiguration {

    @Bean ("user")
    public User User () {
        return new User();
    }

}
