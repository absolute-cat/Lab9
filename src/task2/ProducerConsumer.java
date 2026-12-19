package task2;

import java.io.PrintStream;
import java.nio.charset.StandardCharsets;

/**
 * Producer-consumer:
 *  - 5 потоків-генераторів пишуть рядки в перший буфер;
 *  - 2 потоки-перекладачі переносять рядки з першого буфера в другий;
 *  - головний потік вичитує та друкує 100 повідомлень із другого буфера.
 * Потоки-генератори й потоки-перекладачі є демонами, тому програма
 * завершується одразу після виходу головного потоку.
 */
public class ProducerConsumer {

    private static final int PRODUCERS = 5;
    private static final int TRANSLATORS = 2;
    private static final int BUFFER_CAPACITY = 10;
    private static final int MESSAGES_TO_PRINT = 100;

    private static final String GENERATED = " згенерував повідомлення ";
    private static final String TRANSLATED = " переклав повідомлення ";

    public static void main(String[] args) throws InterruptedException {
        PrintStream out = new PrintStream(System.out, true, StandardCharsets.UTF_8);

        RingBuffer<String> first = new RingBuffer<>(BUFFER_CAPACITY);
        RingBuffer<String> second = new RingBuffer<>(BUFFER_CAPACITY);

        // 1) Потоки-генератори (номери 1..5)
        for (int i = 1; i <= PRODUCERS; i++) {
            Thread producer = new Thread(new Producer(i, first), "producer-" + i);
            producer.setDaemon(true);
            producer.start();
        }

        // 2) Потоки-перекладачі (номери 6..7)
        for (int i = PRODUCERS + 1; i <= PRODUCERS + TRANSLATORS; i++) {
            Thread translator = new Thread(new Translator(i, first, second), "translator-" + i);
            translator.setDaemon(true);
            translator.start();
        }

        // 3) Основний потік вичитує й друкує 100 повідомлень
        for (int i = 1; i <= MESSAGES_TO_PRINT; i++) {
            String message = second.take();
            out.printf("%3d. %s%n", i, message);
        }
        out.println("Основний потік прочитав " + MESSAGES_TO_PRINT
                + " повідомлень і завершується (потоки-демони зупиняться автоматично).");
    }

    /** Генерує рядки «Потік № … згенерував повідомлення …». */
    private static class Producer implements Runnable {
        private final int id;
        private final RingBuffer<String> output;

        Producer(int id, RingBuffer<String> output) {
            this.id = id;
            this.output = output;
        }

        @Override
        public void run() {
            int seq = 0;
            try {
                while (true) {
                    String content = "msg-" + id + "-" + (++seq);
                    output.put("Потік № " + id + GENERATED + content);
                }
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
            }
        }
    }

    /** Переносить рядки з першого буфера у другий: «Потік № … переклав повідомлення …». */
    private static class Translator implements Runnable {
        private final int id;
        private final RingBuffer<String> input;
        private final RingBuffer<String> output;

        Translator(int id, RingBuffer<String> input, RingBuffer<String> output) {
            this.id = id;
            this.input = input;
            this.output = output;
        }

        @Override
        public void run() {
            try {
                while (true) {
                    String original = input.take();
                    // беремо сам текст повідомлення (після слова "повідомлення ")
                    String content = original.substring(original.indexOf(GENERATED) + GENERATED.length());
                    output.put("Потік № " + id + TRANSLATED + content);
                }
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
            }
        }
    }
}
