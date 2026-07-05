package com.example.messagingrabbitmq;

import org.springframework.stereotype.Component;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

@Component
public class Receiver {

	public void receiveMessage(String message) {
		String timestamp = LocalDateTime.now().format(DateTimeFormatter.ofPattern("HH:mm:ss"));
		System.out.println("\n[" + timestamp + "] Получено: " + message);
		System.out.print("Введите сообщение: ");
		System.out.flush();
	}
}