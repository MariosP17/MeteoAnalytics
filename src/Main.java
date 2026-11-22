import ui.ConsoleMenu;

import javax.swing.*;

//TIP To <b>Run</b> code, press <shortcut actionId="Run"/> or
// click the <icon src="AllIcons.Actions.Execute"/> icon in the gutter.
public class Main {
    public static void main(String[] args) {
            // Always launch Swing GUIs on the Event Dispatch Thread
            SwingUtilities.invokeLater(() -> new ConsoleMenu().setVisible(true));
    }
}