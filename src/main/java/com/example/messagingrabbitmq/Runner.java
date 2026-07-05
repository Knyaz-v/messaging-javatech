package com.example.messagingrabbitmq;

import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

import java.util.Scanner;

@Component
public class Runner implements CommandLineRunner {

	private final RabbitTemplate rabbitTemplate;
	private final String instanceId;

	public Runner(RabbitTemplate rabbitTemplate) {
		this.rabbitTemplate = rabbitTemplate;
		this.instanceId = java.util.UUID.randomUUID().toString().substring(0, 8);
	}

	@Override
	public void run(String... args) throws Exception {
		System.out.println("=== Чат-приложение запущено (ID: " + instanceId + ") ===");
		System.out.println("Введите сообщение и нажмите Enter для отправки всем участникам");
		System.out.println("Для выхода введите 'exit'");
		System.out.println("----------------------------------------");

		// Сообщаем о подключении нового участника
		String joinMessage = "👤 Пользователь " + instanceId + " присоединился к чату";
		rabbitTemplate.convertAndSend(MessagingRabbitmqApplication.FANOUT_EXCHANGE_NAME, "", joinMessage);

		// Запускаем чтение ввода с консоли в отдельном потоке
		Thread inputThread = new Thread(() -> {
			try (Scanner scanner = new Scanner(System.in)) {
				while (true) {
					System.out.print("Введите сообщение: ");
					String input = scanner.nextLine();

					if ("exit".equalsIgnoreCase(input.trim())) {
						// Сообщаем о выходе участника перед завершением
						String leaveMessage = "👋 Пользователь " + instanceId + " покинул чат";
						rabbitTemplate.convertAndSend(
								MessagingRabbitmqApplication.FANOUT_EXCHANGE_NAME,
								"",
								leaveMessage
						);
						System.out.println("До свидания!");
						System.exit(0);
						break;
					}

					if (!input.trim().isEmpty()) {
						String message = "[" + instanceId + "]: " + input;
						rabbitTemplate.convertAndSend(
								MessagingRabbitmqApplication.FANOUT_EXCHANGE_NAME,
								"",
								message
						);
					}
				}
			}
		});
		inputThread.setDaemon(false);
		inputThread.start();

		// Держим main поток живым
		inputThread.join();
	}
}