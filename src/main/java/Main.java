import ui.ConsoleUI;

import java.util.Scanner;

public class Main {
    public static void main(String[] args) {
        try (Scanner scanner = new Scanner(System.in)){
            ConsoleUI.start(scanner);
        }
    }
}
