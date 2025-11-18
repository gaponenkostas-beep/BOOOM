package mkr1;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Base64;

interface Message {
    String getText();
}

class SimpleMessage implements Message {
    private String text;

    public SimpleMessage(String text) {
        this.text = text;
    }

    @Override
    public String getText() {
        return text;
    }
}

abstract class MessageDecorator implements Message {
    protected Message message;

    public MessageDecorator(Message message) {
        this.message = message;
    }

    @Override
    public String getText() {
        return message.getText();
    }
}

class TextCompressor extends MessageDecorator {
    public TextCompressor(Message message) {
        super(message);
    }

    @Override
    public String getText() {
        String text = message.getText();
        return text.trim().replaceAll("\\s+", " ");
    }
}

class TextEncryptor extends MessageDecorator {
    public TextEncryptor(Message message) {
        super(message);
    }

    @Override
    public String getText() {
        String text = message.getText();
        return Base64.getEncoder().encodeToString(text.getBytes());
    }
}

class TimestampAdder extends MessageDecorator {
    public TimestampAdder(Message message) {
        super(message);
    }

    @Override
    public String getText() {
        String text = message.getText();
        String timestamp = LocalDateTime.now()
                .format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss"));
        return "[" + timestamp + "] " + text;
    }
}

class myAdder extends MessageDecorator {
    private String authorName;

    public myAdder(Message message, String authorName) {
        super(message);
        this.authorName = authorName;
    }

    @Override
    public String getText() {
        String text = message.getText();
        return text + " — Автор: " + authorName;
    }
}

public class boom {
    public static void main(String[] args) {
        String originalText = "Тестове повідомлення з   багатьма   зайвими пробілами.";

        System.out.println("1. Оригінальне повідомлення:");
        Message msg = new SimpleMessage(originalText);
        System.out.println(msg.getText());
        System.out.println("-".repeat(60));

        msg = new TextCompressor(msg);
        System.out.println("2. Після стискання пробілів:");
        System.out.println(msg.getText());
        System.out.println("-".repeat(60));

        msg = new TextEncryptor(msg);
        System.out.println("3. Після шифрування (Base64):");
        System.out.println(msg.getText());
        System.out.println("-".repeat(60));

        msg = new TimestampAdder(msg);
        System.out.println("4. Після додавання дати та часу:");
        System.out.println(msg.getText());
        System.out.println("-".repeat(60));
        String myName = "Гапоненко Станіслав Максимович";

        msg = new myAdder(msg, myName);
        System.out.println("5. Фінальне повідомлення:");
        System.out.println(msg.getText());
    }
}