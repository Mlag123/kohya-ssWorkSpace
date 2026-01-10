package MLag;

import javafx.application.Platform;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Consumer;

public class MessageBus {

    private static final List<Consumer<String>> listeners = new ArrayList<>();

    public static void addListeners(Consumer<String> listener){
        listeners.add(listener);
    }
    public static void sendMessage(String message) {
        // ВСЕГДА используем Platform.runLater для UI обновлений
        Platform.runLater(() -> {
            for (Consumer<String> listener : listeners) {
                try {
                    listener.accept(message);
                } catch (Exception e) {
                    System.err.println("Ошибка в MessageBus: " + e.getMessage());
                }
            }
        });
    }

    // Альтернатива: отправка без Platform.runLater (для не-UI потоков)
    public static void sendMessageAsync(String message) {
        for (Consumer<String> listener : listeners) {
            try {
                listener.accept(message);
            } catch (Exception e) {
                System.err.println("Ошибка в MessageBus: " + e.getMessage());
            }
        }
    }
}
