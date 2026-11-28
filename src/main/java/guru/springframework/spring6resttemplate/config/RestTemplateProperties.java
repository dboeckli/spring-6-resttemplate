package guru.springframework.spring6resttemplate.config;

import lombok.Getter;
import lombok.Setter;
import org.springframework.boot.context.properties.ConfigurationProperties;

@Getter
@Setter
@ConfigurationProperties(prefix = "rest.template")
public class RestTemplateProperties {

    private final Base base = new Base();

    private final Paths paths = new Paths();

    @Getter
    @Setter
    public static class Base {

        private String url;

    }

    @Getter
    @Setter
    public static class Paths {

        private String listBeers;

        private String beerById;

        private String createBeer;

        private String updateBeer;

        private String deleteBeer;

    }

}
