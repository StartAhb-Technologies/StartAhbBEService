package startup.backend.meetinglanding;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.builder.SpringApplicationBuilder;
import org.springframework.boot.web.servlet.support.SpringBootServletInitializer;
import org.springframework.cloud.openfeign.EnableFeignClients;

@SpringBootApplication
@EnableFeignClients(basePackages = "startup.backend.meetinglanding.feign")
public class StartUpCrmMlBeApplication extends SpringBootServletInitializer {

	@Override
	protected SpringApplicationBuilder configure(SpringApplicationBuilder application) {
		return application.sources(StartUpCrmMlBeApplication.class);
	}

	public static void main(String[] args) {SpringApplication.run(StartUpCrmMlBeApplication.class,args);
	}
}
