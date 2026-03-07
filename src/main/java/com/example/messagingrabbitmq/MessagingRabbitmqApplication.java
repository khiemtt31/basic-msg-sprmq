package com.example.messagingrabbitmq;

import java.net.InetAddress;
import java.net.UnknownHostException;
import java.util.Arrays;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.ConfigurableApplicationContext;
import org.springframework.core.env.Environment;

@SpringBootApplication
public class MessagingRabbitmqApplication {

	private static final Logger log = LoggerFactory.getLogger(MessagingRabbitmqApplication.class);

	public static void main(String[] args) throws UnknownHostException {
		ConfigurableApplicationContext ctx = SpringApplication.run(MessagingRabbitmqApplication.class, args);
		logApplicationStartup(ctx.getEnvironment());
	}

	private static void logApplicationStartup(Environment env) throws UnknownHostException {
		String protocol = "http";
		String serverPort = env.getProperty("server.port", "8080");
		String contextPath = env.getProperty("server.servlet.context-path", "/");
		String hostAddress = InetAddress.getLocalHost().getHostAddress();
		String[] profiles = env.getActiveProfiles().length > 0
				? env.getActiveProfiles()
				: env.getDefaultProfiles();

		log.info("""

			----------------------------------------------------------
			Application '{}' is running!
			Profile(s):   {}
			Local URL:    {}://localhost:{}{}
			External URL: {}://{}:{}{}
			----------------------------------------------------------""",
				env.getProperty("spring.application.name", "MessagingRabbitmq"),
				Arrays.toString(profiles),
				protocol, serverPort, contextPath,
				protocol, hostAddress, serverPort, contextPath);
	}

}
