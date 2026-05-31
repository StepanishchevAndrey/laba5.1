package ru.university.textbot;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.telegram.telegrambots.longpolling.TelegramBotsLongPollingApplication;
import org.telegram.telegrambots.meta.exceptions.TelegramApiException;
import ru.university.textbot.config.BotConfig;

public class TextBotApplication {

    private static final Logger logger = LoggerFactory.getLogger(TextBotApplication.class);

    public static void main(String[] args) {
        // Принудительно включаем TLS
        System.setProperty("https.protocols", "TLSv1.2,TLSv1.3");
        System.setProperty("jdk.tls.client.protocols", "TLSv1.2,TLSv1.3");

        // Включаем использование системного прокси
        System.setProperty("java.net.useSystemProxies", "true");

        TextProcessorBot bot = new TextProcessorBot();

        try (TelegramBotsLongPollingApplication app = new TelegramBotsLongPollingApplication()) {

            // Регистрируем бота
            app.registerBot(BotConfig.BOT_TOKEN, bot);

            logger.info("Бот успешно запущен!");
            logger.info("Имя бота: @{}", BotConfig.BOT_USERNAME);
            logger.info("Ожидание сообщений... (шифр рельсовой изгороди, глубина 3)");
            logger.info("Команды: /start, /help, /decode текст");
            logger.info("Прокси: 127.0.0.1:10808 (SOCKS)");
            logger.info("Для остановки нажмите Ctrl+C");

            // Бесконечное ожидание
            Thread.currentThread().join();

        } catch (TelegramApiException e) {
            logger.error("❌ Ошибка Telegram API: {}", e.getMessage(), e);
        } catch (InterruptedException e) {
            logger.info("Бот остановлен");
            Thread.currentThread().interrupt();
        } catch (Exception e) {
            logger.error("❌ Неожиданная ошибка: {}", e.getMessage(), e);
        }
    }
}