import characters.PlayerCharacter;
import characters.Slime;
import effects.HealingEffect;
import items.Item;
import java.awt.BorderLayout;
import java.awt.CardLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.GridLayout;
import javax.swing.BorderFactory;
import javax.swing.DefaultListModel;
import javax.swing.JButton;
import javax.swing.JDialog;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JList;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JProgressBar;
import javax.swing.JScrollPane;
import javax.swing.JTextArea;
import javax.swing.JTextField;
import javax.swing.ListSelectionModel;
import javax.swing.SwingConstants;

public class MainMenuGUI {
	private static final Color BACKGROUND = new Color(28, 35, 32);
	private static final Color PANEL = new Color(42, 52, 46);
	private static final Color ACCENT = new Color(167, 197, 126);
	private static final Color TEXT = new Color(239, 239, 220);

	private final JFrame frame;
	private final CardLayout cards = new CardLayout();
	private final JPanel screens = new JPanel(cards);
	private final JTextField nameField = new JTextField("Alchemist", 18);
	private final JLabel playerName = new JLabel();
	private final JLabel playerHealth = new JLabel();
	private final JLabel enemyHealth = new JLabel();
	private final JProgressBar playerHealthBar = new JProgressBar();
	private final JProgressBar enemyHealthBar = new JProgressBar();
	private final JTextArea battleLog = new JTextArea();
	private final JButton brewButton = new JButton("Brew a potion");
	private final JButton inventoryButton = new JButton("Inventory");
	private final JButton statusButton = new JButton("Check status");
	private final JButton leaveButton = new JButton("Leave battle");

	private PlayerCharacter player;
	private Slime enemy;
	private Inventory inventory = new Inventory();
	private boolean battleFinished;

	public MainMenuGUI(JFrame frame) {
		this.frame = frame;
		frame.setTitle("The Alchemist");
		frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
		frame.setMinimumSize(new Dimension(760, 560));
		frame.setSize(900, 660);
		frame.setLocationRelativeTo(null);

		screens.add(createTitleScreen(), "title");
		screens.add(createBattleScreen(), "battle");
		frame.setContentPane(screens);
		cards.show(screens, "title");
	}

	private JPanel createTitleScreen() {
		JPanel root = new JPanel(new BorderLayout());
		root.setBackground(BACKGROUND);
		root.setBorder(BorderFactory.createEmptyBorder(60, 90, 60, 90));

		JPanel content = new JPanel(new GridLayout(0, 1, 0, 18));
		content.setOpaque(false);
		JLabel title = new JLabel("THE ALCHEMIST", SwingConstants.CENTER);
		title.setForeground(ACCENT);
		title.setFont(new Font(Font.SERIF, Font.BOLD, 38));

		JLabel nameLabel = new JLabel("Type your name in the field below and then begin!", SwingConstants.CENTER);
		nameLabel.setForeground(TEXT);
		nameField.setHorizontalAlignment(SwingConstants.CENTER);
		nameField.setFont(new Font(Font.SANS_SERIF, Font.PLAIN, 16));

		JButton playButton = styledButton("Begin adventure");
		playButton.addActionListener(event -> startBattle());

		content.add(title);
		content.add(nameLabel);
		content.add(nameField);
		content.add(playButton);
		root.add(content, BorderLayout.CENTER);
		return root;
	}

	private JPanel createBattleScreen() {
		JPanel root = new JPanel(new BorderLayout(18, 18));
		root.setBackground(BACKGROUND);
		root.setBorder(BorderFactory.createEmptyBorder(24, 28, 24, 28));

		JLabel heading = new JLabel("A wild slime appears", SwingConstants.CENTER);
		heading.setForeground(ACCENT);
		heading.setFont(new Font(Font.SERIF, Font.BOLD, 26));
		root.add(heading, BorderLayout.NORTH);

		JPanel combatants = new JPanel(new GridLayout(1, 2, 18, 0));
		combatants.setOpaque(false);
		combatants.add(createCombatantPanel(playerName, playerHealth, playerHealthBar));
		combatants.add(createCombatantPanel(new JLabel("Slime"), enemyHealth, enemyHealthBar));

		battleLog.setEditable(false);
		battleLog.setLineWrap(true);
		battleLog.setWrapStyleWord(true);
		battleLog.setFont(new Font(Font.MONOSPACED, Font.PLAIN, 13));
		battleLog.setBackground(new Color(22, 27, 24));
		battleLog.setForeground(TEXT);
		battleLog.setBorder(BorderFactory.createEmptyBorder(12, 12, 12, 12));
		JScrollPane logScroll = new JScrollPane(battleLog);
		logScroll.setBorder(BorderFactory.createTitledBorder(
				BorderFactory.createLineBorder(new Color(86, 102, 89)), "Battle log"));

		JPanel center = new JPanel(new BorderLayout(0, 18));
		center.setOpaque(false);
		center.add(combatants, BorderLayout.NORTH);
		center.add(logScroll, BorderLayout.CENTER);
		root.add(center, BorderLayout.CENTER);

		JPanel actions = new JPanel(new GridLayout(1, 4, 10, 0));
		actions.setOpaque(false);
		brewButton.addActionListener(event -> openBrewDialog());
		inventoryButton.addActionListener(event -> showInventory());
		statusButton.addActionListener(event -> showStatus());
		leaveButton.addActionListener(event -> leaveBattle());
		actions.add(brewButton);
		actions.add(inventoryButton);
		actions.add(statusButton);
		actions.add(leaveButton);
		root.add(actions, BorderLayout.SOUTH);
		return root;
	}

	private JPanel createCombatantPanel(JLabel title, JLabel health, JProgressBar bar) {
		JPanel panel = new JPanel(new GridLayout(0, 1, 0, 10));
		panel.setBackground(PANEL);
		panel.setBorder(BorderFactory.createEmptyBorder(18, 20, 18, 20));
		title.setHorizontalAlignment(SwingConstants.CENTER);
		title.setForeground(TEXT);
		title.setFont(new Font(Font.SANS_SERIF, Font.BOLD, 18));
		health.setForeground(TEXT);
		health.setHorizontalAlignment(SwingConstants.CENTER);
		bar.setStringPainted(true);
		bar.setForeground(ACCENT);
		bar.setBackground(BACKGROUND);
		bar.setBorderPainted(false);
		panel.add(title);
		panel.add(health);
		panel.add(bar);
		return panel;
	}

	private JButton styledButton(String text) {
		JButton button = new JButton(text);
		button.setFont(new Font(Font.SANS_SERIF, Font.BOLD, 15));
		button.setForeground(BACKGROUND);
		button.setBackground(ACCENT);
		button.setFocusPainted(false);
		button.setPreferredSize(new Dimension(190, 44));
		return button;
	}

	private void startBattle() {
		String name = nameField.getText().trim();
		if (name.isEmpty()) {
			name = "Alchemist";
		}

		inventory = new Inventory();
		player = new PlayerCharacter(name, "A resourceful traveling alchemist.", 10, 0, 0, 0);
		enemy = new Slime("Slime", "A sticky, wobbling opponent.", 15, 0, 10, 1);
		playerName.setText(player.get_name());
		enemy.set_damage(1);
		player.set_damage(1);

		inventory.add_item(new Item("Roses", "Offer a lovely helping of thorns.", 10,
				new HealingEffect("Instant Damage", "damaged", 1, -3)));
		inventory.add_item(new Item("Daisies", "They have a healing aura to them.", 3,
				new HealingEffect("Healing", "healed", 2, 3)));
		inventory.add_item(new Item("Poison Ivy", "It has an anti-healing aura to it.", 1,
				new HealingEffect("Poison", "poisoned", 5, -1)));

		battleFinished = false;
		battleLog.setText("The encounter begins. Brew ingredients into a potion and choose a target.\n");
		cards.show(screens, "battle");
		updateHealth();
		updateActions();
		updateInventoryButton();
	}

	private void openBrewDialog() {
		if (battleFinished) {
			return;
		}

		Brew brew = new Brew(inventory);
		JDialog dialog = new JDialog(frame, "Brew a potion", true);
		dialog.setDefaultCloseOperation(JDialog.DO_NOTHING_ON_CLOSE);
		dialog.setLayout(new BorderLayout(12, 12));
		dialog.getRootPane().setBorder(BorderFactory.createEmptyBorder(14, 14, 14, 14));

		DefaultListModel<String> availableModel = new DefaultListModel<>();
		DefaultListModel<String> ingredientsModel = new DefaultListModel<>();
		JList<String> availableList = new JList<>(availableModel);
		JList<String> ingredientsList = new JList<>(ingredientsModel);
		availableList.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
		ingredientsList.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
		refreshIngredientLists(availableModel, ingredientsModel, brew);
		availableList.addListSelectionListener(event -> {
			if (!event.getValueIsAdjusting() && availableList.getSelectedIndex() >= 0) {
				int index = availableList.getSelectedIndex();
				brew.add_ingredient(index);
				inventory.check_empty(index);
				refreshIngredientLists(availableModel, ingredientsModel, brew);
			}
		});
		ingredientsList.addListSelectionListener(event -> {
			if (!event.getValueIsAdjusting() && ingredientsList.getSelectedIndex() >= 0) {
				brew.remove_ingredient(ingredientsList.getSelectedIndex());
				refreshIngredientLists(availableModel, ingredientsModel, brew);
			}
		});

		JPanel lists = new JPanel(new GridLayout(1, 2, 12, 0));
		lists.add(listPanel("Click an ingredient to add it", availableList));
		lists.add(listPanel("Click an ingredient to return it", ingredientsList));
		dialog.add(lists, BorderLayout.CENTER);

		JPanel controls = new JPanel(new GridLayout(1, 2, 8, 0));
		JButton throwButton = styledButton("Throw potion");
		JButton cancelButton = new JButton("Cancel");
		throwButton.addActionListener(event -> {
			Object[] targets = {player.get_name(), enemy.get_name()};
			Object target = JOptionPane.showInputDialog(dialog, "Choose a target:",
					"Throw potion", JOptionPane.QUESTION_MESSAGE, null, targets, targets[1]);
			if (target == null) {
				return;
			}
			if (target.equals(player.get_name())) {
				brew.apply(player);
			} else {
				brew.apply(enemy);
			}
			appendLog(player.get_name() + " throws a potion at " + target + ".");
			dialog.dispose();
			updateInventoryButton();
			runEnemyTurn();
		});
		cancelButton.addActionListener(event -> {
			for (int i = brew.get_ingredients_size() - 1; i >= 0; i--) {
				brew.remove_ingredient(i);
			}
			dialog.dispose();
			updateInventoryButton();
		});
		controls.add(throwButton);
		controls.add(cancelButton);
		dialog.add(controls, BorderLayout.SOUTH);
		dialog.setSize(620, 340);
		dialog.setLocationRelativeTo(frame);
		dialog.setVisible(true);
	}

	private JPanel listPanel(String title, JList<String> list) {
		JPanel panel = new JPanel(new BorderLayout(0, 6));
		panel.add(new JLabel(title), BorderLayout.NORTH);
		panel.add(new JScrollPane(list), BorderLayout.CENTER);
		return panel;
	}

	private void refreshIngredientLists(DefaultListModel<String> available,
			DefaultListModel<String> ingredients, Brew brew) {
		available.clear();
		ingredients.clear();
		for (int i = 0; i < inventory.get_size(); i++) {
			available.addElement(i + ". " + inventory.get_item(i).get_item_info_string());
		}
		for (int i = 0; i < brew.get_ingredients_size(); i++) {
			ingredients.addElement(i + ". " + brew.get_ingredient_name(i));
		}
	}

	private void runEnemyTurn() {
		if (enemy.get_hp() <= 0) {
			finishBattle(true);
			return;
		}

		String effects = enemy.run_effects();
		if (!effects.isEmpty()) {
			appendLog("Slime " + effects.trim().replace("\n", ", "));
		}
		if (enemy.get_hp() > 0) {
			player.change_hp(-enemy.get_dmg());
			appendLog("Slime attacks for " + enemy.get_dmg() + " damage.");
		}

		if (player.get_hp() <= 0) {
			finishBattle(false);
			return;
		}
		String playerEffects = player.run_effects();
		if (!playerEffects.isEmpty()) {
			appendLog(player.get_name() + " " + playerEffects.trim().replace("\n", ", "));
		}
		updateHealth();
		if (player.get_hp() <= 0) {
			finishBattle(false);
		} else if (enemy.get_hp() <= 0) {
			finishBattle(true);
		}
	}

	private void finishBattle(boolean won) {
		battleFinished = true;
		appendLog(won ? "Victory! The slime has been defeated." : player.get_name() + " has fallen.");
		updateHealth();
		updateActions();
		leaveButton.setText("Return to title");
	}

	private void updateHealth() {
		if (player == null || enemy == null) {
			return;
		}
		setHealth(playerHealth, playerHealthBar, player.get_hp(), player.get_max_hp());
		setHealth(enemyHealth, enemyHealthBar, enemy.get_hp(), enemy.get_max_hp());
	}

	private void setHealth(JLabel label, JProgressBar bar, int current, int maximum) {
		label.setText(current + " / " + maximum + " HP");
		bar.setMaximum(maximum);
		bar.setValue(Math.max(0, Math.min(current, maximum)));
		bar.setString(current + " / " + maximum);
	}

	private void updateActions() {
		brewButton.setEnabled(!battleFinished);
		inventoryButton.setEnabled(!battleFinished);
		statusButton.setEnabled(!battleFinished);
	}

	private void updateInventoryButton() {
		inventoryButton.setText("Inventory (" + inventory.get_size() + ")");
	}

	private void appendLog(String message) {
		battleLog.append(message + "\n");
		battleLog.setCaretPosition(battleLog.getDocument().getLength());
	}

	private void showInventory() {
		showTextDialog("Inventory", inventory.print_inventory());
	}

	private void showStatus() {
		String status = player.get_name() + "\n" + player.get_desc() + "\n\n"
				+ player.get_hp() + "/" + player.get_max_hp() + " HP\n\n"
				+ effectsText(player) + "\n\n"
				+ enemy.get_name() + "\n" + enemy.get_desc() + "\n\n"
				+ enemy.get_hp() + "/" + enemy.get_max_hp() + " HP\n\n"
				+ effectsText(enemy);
		showTextDialog("Character status", status);
	}

	private void showTextDialog(String title, String text) {
		JTextArea details = new JTextArea(text, 12, 34);
		details.setEditable(false);
		details.setLineWrap(true);
		details.setWrapStyleWord(true);
		details.setCaretPosition(0);
		JOptionPane.showMessageDialog(frame, new JScrollPane(details), title,
				JOptionPane.INFORMATION_MESSAGE);
	}

	private String effectsText(characters.Character character) {
		StringBuilder text = new StringBuilder("Active effects:");
		if (character.get_effects_size() == 0) {
			return text.append(" none").toString();
		}
		for (int i = 0; i < character.get_effects_size(); i++) {
			text.append("\n - ").append(character.get_effect(i).get_effect_info());
		}
		return text.toString();
	}

	private void leaveBattle() {
		if (!battleFinished) {
			int choice = JOptionPane.showConfirmDialog(frame,
					"Leave this encounter? Your progress in this battle will be lost.",
					"Leave battle", JOptionPane.YES_NO_OPTION);
			if (choice != JOptionPane.YES_OPTION) {
				return;
			}
		}
		leaveButton.setText("Leave battle");
		cards.show(screens, "title");
	}
}
