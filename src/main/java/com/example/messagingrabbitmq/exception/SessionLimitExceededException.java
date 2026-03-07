package com.example.messagingrabbitmq.exception;

public class SessionLimitExceededException extends RuntimeException {

	public SessionLimitExceededException(String message) {
		super(message);
	}

}
