package Step2.Module2;

import Step2.Module2.Config.AppConfiguration;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cloud.client.discovery.EnableDiscoveryClient;
import org.springframework.context.ConfigurableApplicationContext;
import org.springframework.context.annotation.AnnotationConfigApplicationContext;
import org.springframework.scheduling.annotation.EnableScheduling;

import java.util.LinkedList;

@SpringBootApplication
@EnableDiscoveryClient
@EnableScheduling
public class Main {


    public static void main(String[] args) {
        SpringApplication.run(Main.class, args);
    }

}

