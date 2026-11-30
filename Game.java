import javax.swing.*;

/**
 * Starts The Alchemist's Swing interface.
 */
public class Game {
	public static void main(String[] args) {
		SwingUtilities.invokeLater(() -> {
			JFrame frame = new JFrame();
			new MainMenuGUI(frame);
			frame.setVisible(true);
		});
	}
}