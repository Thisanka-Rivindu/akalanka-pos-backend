package lk.acpt.akalanka_hotel_pos_backend;

import lk.acpt.akalanka_hotel_pos_backend.config.AppProperties;
import lk.acpt.akalanka_hotel_pos_backend.util.DateUtil;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.context.properties.EnableConfigurationProperties;

import java.util.TimeZone;

@SpringBootApplication
@EnableConfigurationProperties(AppProperties.class)
public class AkalankaHotelPosBackendApplication {

	static {
		// All business dates (bill numbers, reports) are in Sri Lanka time.
		TimeZone.setDefault(TimeZone.getTimeZone(DateUtil.ZONE));
	}

	public static void main(String[] args) {
		SpringApplication.run(AkalankaHotelPosBackendApplication.class, args);
	}

}
