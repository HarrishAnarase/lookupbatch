package com.wipro.batch;

import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.DefaultApplicationArguments;
import org.springframework.boot.SpringApplication;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;


public class LookupbatchApplication {
	 private static final Logger logger = LoggerFactory.getLogger(LookupbatchApplication.class);

	public static void main(String[] args) {
//		SpringApplication.run(LookupbatchApplication.class, args);
		System.exit(new LookupbatchApplication().run(args));
		System.out.println("asdfgh");
	}
	   public int run(String[] args) {
	        logger.info("Start running jobs...");

	        ApplicationArguments applicationArguments = new DefaultApplicationArguments(args);

	        // Assuming super.run(applicationArguments) executes the batch job
	        int ret = super.run(applicationArguments);

	        logger.info(String.format("Finished running jobs with exit code %d", ret));
	        return ret;
	    }
}
