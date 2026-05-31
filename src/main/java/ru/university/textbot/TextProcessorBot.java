package ru.university.textbot;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.telegram.telegrambots.client.okhttp.OkHttpTelegramClient;
import org.telegram.telegrambots.longpolling.util.LongPollingSingleThreadUpdateConsumer;
import org.telegram.telegrambots.meta.api.methods.send.SendMessage;
import org.telegram.telegrambots.meta.api.objects.Update;
import org.telegram.telegrambots.meta.exceptions.TelegramApiException;
import org.telegram.telegrambots.meta.generics.TelegramClient;
import ru.university.textbot.config.BotConfig;
import ru.university.textbot.processor.TextProcessor;
import okhttp3.OkHttpClient;
import java.util.concurrent.TimeUnit;

public class TextProcessorBot implements LongPollingSingleThreadUpdateConsumer {

    private static final Logger logger = LoggerFactory.getLogger(TextProcessorBot.class);
    private final TelegramClient telegramClient;
    private final TextProcessor textProcessor;

    public TextProcessorBot() {

        // Вариант 1: SOCKS прокси (попробуй сначала этот)
        System.setProperty("socksProxyHost", "127.0.0.1");
        System.setProperty("socksProxyPort", "10808");


        OkHttpClient okHttpClient = new OkHttpClient.Builder()
                .connectTimeout(60, TimeUnit.SECONDS)
                .readTimeout(60, TimeUnit.SECONDS)
                .writeTimeout(60, TimeUnit.SECONDS)
                .retryOnConnectionFailure(true)
                .build();

        // Инициализируем Telegram клиент
        this.telegramClient = new OkHttpTelegramClient(okHttpClient, BotConfig.BOT_TOKEN);

        // Инициализируем шифровальщик с глубиной 3 (23 вариант)
        this.textProcessor = new TextProcessor(3);

        logger.info("✅ Бот инициализирован (шифр рельсовой изгороди, глубина 3)");
        logger.info("🔧 Прокси настроен: 127.0.0.1:10808 (SOCKS)");
    }

    @Override
    public void consume(Update update) {
        // Логируем каждое полученное обновление
        if (update.hasMessage() && update.getMessage().hasText()) {
            String userMessage = update.getMessage().getText();
            long chatId = update.getMessage().getChatId();
            String userName = update.getMessage().getFrom().getFirstName();

            logger.info("💬 Сообщение от {}: {}", userName, userMessage);

            String response;

            // Обработка команд
            if (userMessage.equals("/start")) {
                response = "🔐 Привет, " + userName + "! Я бот с шифром 'рельсовой изгороди' (глубина 3).\n\n" +
                        "Отправь текст, и я зашифрую его.\n\n" +
                        "📝 Пример: ПРИВЕТМИР → " + textProcessor.encode("ПРИВЕТМИР");

            } else if (userMessage.equals("/help")) {
                response = "📖 *Как работает шифр:*\n" +
                        "Буквы располагаются зигзагом по трём строкам, затем считываются построчно.\n\n" +
                        "*Примеры:*\n" +
                        "ПРИВЕТМИР → " + textProcessor.encode("ПРИВЕТМИР") + "\n" +
                        "HELLO → " + textProcessor.encode("HELLO") + "\n\n" +
                        "*Команды:*\n" +
                        "/decode текст — расшифровать сообщение\n" +
                        "/start — приветствие\n" +
                        "/help — эта справка";

            } else if (userMessage.startsWith("/decode ")) {
                // Расшифровка сообщения
                String toDecode = userMessage.substring(8);
                String decoded = textProcessor.decode(toDecode);
                response = "🔓 *Расшифровано:*\n`" + decoded + "`";
                logger.info("🔓 Расшифровано: {} → {}", toDecode, decoded);

            } else {
                // Шифрование сообщения
                String encrypted = textProcessor.encode(userMessage);
                response = "🔒 *Зашифровано:*\n`" + encrypted + "`";
                logger.info("🔐 Зашифровано: {} → {}", userMessage, encrypted);
            }

            // Создаем ответное сообщение
            SendMessage reply = SendMessage.builder()
                    .chatId(chatId)
                    .text(response)
                    .parseMode("Markdown")
                    .build();

            // Отправляем ответ
            try {
                telegramClient.execute(reply);
                logger.info("✅ Ответ отправлен пользователю {}", chatId);
            } catch (TelegramApiException e) {
                logger.error("❌ Ошибка отправки сообщения: {}", e.getMessage(), e);

                // Пробуем отправить без форматирования
                try {
                    SendMessage plainReply = SendMessage.builder()
                            .chatId(chatId)
                            .text("Извините, произошла ошибка. Попробуйте позже.")
                            .build();
                    telegramClient.execute(plainReply);
                } catch (TelegramApiException ex) {
                    logger.error("❌ Не удалось отправить даже сообщение об ошибке", ex);
                }
            }
        } else {
            logger.debug("📨 Получено обновление без текста");
        }
    }
}