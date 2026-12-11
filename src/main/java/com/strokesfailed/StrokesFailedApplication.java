package com.strokesfailed;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.ImportRuntimeHints;

/**
 * Post-round golf review: players step through their round, log the shots that went badly
 * and why, and find the conditions behind their worst shots.
 */
@SpringBootApplication
@ImportRuntimeHints(StrokesFailedRuntimeHints.class)
public class StrokesFailedApplication {

	public static void main(String[] args) {
		SpringApplication.run(StrokesFailedApplication.class, args);
	}

}
