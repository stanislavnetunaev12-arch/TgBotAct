import java.util.Scanner;

/**
 * Класс для работы с консольным вводом и выводом.
 */
public class ConsoleInterface {
    /**
     * Сканер для чтения ввода пользователя.
     */
    private final Scanner scanner;

    /**
     * Создает консольный интерфейс.
     */
    public ConsoleInterface() {
        this.scanner = new Scanner(System.in);
    }

    /**
     * Выводит сообщение в консоль.
     *
     * @param message текст сообщения
     */
    public void displayMessage(String message) {
        System.out.println(message);
    }

    /**
     * Читает строку от пользователя.
     *
     * @return введенная строка
     */
    public String getUserInput() {
        System.out.print("Твой ответ: ");
        return scanner.nextLine();
    }

    /**
     * Закрывает сканер.
     */
    public void close() {
        scanner.close();
    }
}
