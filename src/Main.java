import ui.ConsoleMenu;

import javax.swing.*;

public class Main {
    public static void main(String[] args) {
            // Always launch Swing GUIs on the Event Dispatch Thread
            SwingUtilities.invokeLater(() -> new ConsoleMenu().setVisible(true));
    }
}