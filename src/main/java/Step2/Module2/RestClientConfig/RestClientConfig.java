package Step2.Module2.RestClientConfig;


import org.springframework.cloud.client.loadbalancer.LoadBalanced;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Primary;
import org.springframework.web.client.RestClient;

@Configuration
public class RestClientConfig {


    // 1. ЧИСТЫЙ Билдер. Eureka возьмет его по умолчанию (благодаря @Primary)
    @Bean
    @Primary
    public RestClient.Builder regularRestClientBuilder() {
        return RestClient.builder();
    }

    // 2. БАЛАНСИРУЕМЫЙ Билдер. Он нужен только для вызовов микросервисов
    @Bean
    @LoadBalanced
    public RestClient.Builder loadBalancedRestClientBuilder() {
        return RestClient.builder();
    }
}
