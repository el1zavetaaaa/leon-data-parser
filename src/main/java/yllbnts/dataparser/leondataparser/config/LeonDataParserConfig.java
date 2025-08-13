package yllbnts.dataparser.leondataparser.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.client.RestTemplate;

/**
 * @author yelyzavetalubenets
 **/
@Configuration
public class LeonDataParserConfig {

    @Bean
    public RestTemplate restTemplate() {
        return new RestTemplate();
    }
}
