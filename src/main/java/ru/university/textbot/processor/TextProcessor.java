package ru.university.textbot.processor;

public class TextProcessor {

    private final int depth;

    public TextProcessor(int depth) {
        this.depth = depth; // глубина рельсовой изгороди
    }

    // Шифрование текста
    public String encode(String message) {
        if (message == null || message.isEmpty()) return "";

        StringBuilder[] rails = new StringBuilder[depth];
        for (int i = 0; i < depth; i++) {
            rails[i] = new StringBuilder();
        }

        int rail = 0;
        boolean down = true;

        for (char c : message.toCharArray()) {
            rails[rail].append(c);

            if (rail == 0) down = true;
            else if (rail == depth - 1) down = false;

            rail += down ? 1 : -1;
        }

        StringBuilder result = new StringBuilder();
        for (StringBuilder sb : rails) {
            result.append(sb);
        }

        return result.toString();
    }

    // Расшифровка текста
    public String decode(String cipher) {
        if (cipher == null || cipher.isEmpty()) return "";

        int n = cipher.length();
        char[] result = new char[n];

        // Шаг 1: Создаем шаблон "рельсов"
        boolean[] railDirDown = new boolean[n]; // только для направления
        int rail = 0;
        boolean down = true;
        for (int i = 0; i < n; i++) {
            railDirDown[i] = down; // true — вниз, false — вверх
            if (rail == 0) down = true;
            else if (rail == 2) down = false; // глубина = 3
            rail += down ? 1 : -1;
        }

        // Шаг 2: Считаем сколько символов на каждом рельсе
        int[] railLengths = new int[3];
        rail = 0;
        down = true;
        for (int i = 0; i < n; i++) {
            railLengths[rail]++;
            if (rail == 0) down = true;
            else if (rail == 2) down = false;
            rail += down ? 1 : -1;
        }

        // Шаг 3: Заполняем рельсы символами
        char[][] rails = new char[3][];
        int index = 0;
        for (int r = 0; r < 3; r++) {
            rails[r] = cipher.substring(index, index + railLengths[r]).toCharArray();
            index += railLengths[r];
        }

        // Шаг 4: Восстанавливаем исходный порядок
        int[] railPos = new int[3];
        rail = 0;
        down = true;
        for (int i = 0; i < n; i++) {
            result[i] = rails[rail][railPos[rail]++];
            if (rail == 0) down = true;
            else if (rail == 2) down = false;
            rail += down ? 1 : -1;
        }

        return new String(result);
    }

}
