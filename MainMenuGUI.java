import java.awt.BorderLayout;
import java.awt.CardLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.GridLayout;
import java.util.List;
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

/**
 * The main GUI class that handles all swing components and interactions.
 */
public class MainMenuGUI {
	/**
	 * Interface for actions that the GUI can trigger. Implemented by the Game class.
	 */
	public interface Actions {
		/**
		 * Interface for startGame
		 * @param playerName player name
		 */
		void startGame(String playerName);
		
		/**
		 * Interface for startGame
		 */
		void scavenge();

		/**
		 * Interface for startEncounter
		 */
		void startEncounter();

		/**
		 * Interface for travel
		 */
		void travel();

		/**
		 * Interface for battleComplete
		 */
		void battleComplete();

		/**
		 * Interface for brewPotion
		 */
		void brewPotion();

		/**
		 * Interface for showInventory
		 */
		void showInventory();

		/**
		 * Interface for showStatus
		 */
		void showStatus();

		/**
		 * Interface for leaveBattle
		 */
		void leaveBattle();

		/**
		 * Interface for addIngredient
		 * @param index index of ingredient
		 */
		void addIngredient(int index);

		/**
		 * Interface for removeIngredient
		 * @param index index of ingredient
		 */
		void removeIngredient(int index);

		/**
		 * Interface for throwPotion
		 * @param targetPlayer true = player, false = enemy
		 */
		void throwPotion(boolean targetPlayer);

		/**
		 * Interface for cancelBrew
		 */
		void cancelBrew();
	}

	private static final Color BACKGROUND = new Color(28, 35, 32);
	private static final Color PANEL = new Color(42, 52, 46);
	private static final Color ACCENT = new Color(167, 197, 126);
	private static final Color TEXT = new Color(239, 239, 220);

	private final JFrame frame;
	private final CardLayout cards = new CardLayout();
	private final JPanel screens = new JPanel(cards);
	private final JTextField nameField = new JTextField("Alchemist", 18);
	private final JLabel locationName = new JLabel("", SwingConstants.CENTER);
	private final JTextArea locationDescription = new JTextArea();
	private final JLabel battleHeading = new JLabel("", SwingConstants.CENTER);
	private final JLabel playerName = new JLabel();
	private final JLabel playerHealth = new JLabel();
	private final JLabel enemyName = new JLabel("Slime");
	private final JLabel enemyHealth = new JLabel();
	private final JProgressBar playerHealthBar = new JProgressBar();
	private final JProgressBar enemyHealthBar = new JProgressBar();
	private final JTextArea battleLog = new JTextArea();
	private final JButton brewButton = new JButton("Brew a potion");
	private final JButton inventoryButton = new JButton("Inventory");
	private final JButton statusButton = new JButton("Check status");
	private final JButton leaveButton = new JButton("Leave battle");

	private Actions actions;
	private boolean battleComplete;
	private JDialog brewDialog;
	private DefaultListModel<String> inventoryModel;
	private DefaultListModel<String> brewModel;

	/**
	 * Constructor for the frame and all of its screens.
	 * @param frame JFrame of the application
	 */
	public MainMenuGUI(JFrame frame) {
		this.frame = frame;
		frame.setTitle("The Alchemist");
		frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
		frame.setMinimumSize(new Dimension(760, 560));
		frame.setSize(900, 660);
		frame.setLocationRelativeTo(null);

		screens.add(createTitleScreen(), "title");
		screens.add(createLocationScreen(), "location");
		screens.add(createBattleScreen(), "battle");
		frame.setContentPane(screens);
		showTitle();
	}

	/**
	 * Set the actions of the GUI
	 * @param actions the actions
	 */
	public void setActions(Actions actions) {
		this.actions = actions;
	}

	/**
	 * Display the title screen
	 */
	public void showTitle() {
		cards.show(screens, "title");
	}

	/**
	 * Displays the Location Overview
	 * @param name location name
	 * @param description location description
	 */
	public void showLocationOverview(String name, String description) {
		locationName.setText(name);
		locationDescription.setText(description);
		cards.show(screens, "location");
	}

	/**
	 * Constructs the menu for travelling to a different location
	 * @param destinations list of locations that can be travelled to
	 * @return Option Dialog
	 */
	public int chooseTravelDestination(List<String> destinations) {
		return JOptionPane.showOptionDialog(frame, "Choose a destination:", "Travel",
				JOptionPane.DEFAULT_OPTION, JOptionPane.QUESTION_MESSAGE, null,
				destinations.toArray(), destinations.isEmpty() ? null : destinations.get(0));
	}

	/**
	 * Displays a message window
	 * @param title frame title
	 * @param message dialog message
	 */
	public void showMessage(String title, String message) {
		JOptionPane.showMessageDialog(frame, message, title, JOptionPane.INFORMATION_MESSAGE);
	}

	/**
	 * Returns the name entered in the Player Name text field
	 * @return name
	 */
	public String getEnteredPlayerName() {
		return nameField.getText().trim();
	}

	/**
	 * Display the Battle View
	 * @param player player name
	 */
	public void showBattle(String player) {
		battleComplete = false;
		playerName.setText(player);
		battleLog.setText("");
		leaveButton.setText("Leave battle");
		cards.show(screens, "battle");
	}

	/**
	 * Refreshes Battle View components for the player and enemy
	 * @param player player name
	 * @param playerHp player health
	 * @param playerMaxHp player max health
	 * @param enemy enemy name
	 * @param enemyHp enemy health
	 * @param enemyMaxHp enemy max health
	 * @param player_effects List of effects the player has
	 * @param enemy_effects list of effects the enemy has
	 */
	public void updateCombatants(String player, int playerHp, int playerMaxHp,String enemy, int enemyHp, int enemyMaxHp, String player_effects, String enemy_effects) {
		playerName.setText(player);
		enemyName.setText(enemy);
		battleHeading.setText("Encounter: " + enemy);
		setHealth(playerHealth, playerHealthBar, playerHp, playerMaxHp, player_effects);
		setHealth(enemyHealth, enemyHealthBar, enemyHp, enemyMaxHp, enemy_effects);
	}

	/**
	 * Adds text to the battle log
	 * @param message the text to add
	 */
	public void appendBattleLog(String message) {
		if (!message.isEmpty()) {
			battleLog.append(message);
			if (!message.endsWith("\n")) {
				battleLog.append("\n");
			}
			battleLog.setCaretPosition(battleLog.getDocument().getLength());
		}
	}

	/**
	 * Enables / Disables the buttons on the Battle View.
	 * @param enabled true = enabled
	 */
	public void setBattleActionsEnabled(boolean enabled) {
		brewButton.setEnabled(enabled);
		inventoryButton.setEnabled(enabled);
		statusButton.setEnabled(enabled);
	}

	/**
	 * Displays results for a completed battle and changes the battle view to reflect that.
	 * @param message victory message to add to battle log
	 */
	public void showBattleResult(String message) {
		appendBattleLog(message);
		setBattleActionsEnabled(false);
		battleComplete = true;
		leaveButton.setText("Return to location");
		JOptionPane.showMessageDialog(frame, message, "Battle complete", JOptionPane.INFORMATION_MESSAGE);
	}

	/**
	 * Display a dialog of the inventory
	 * @param contents inventory string
	 */
	public void showInventory(String contents) {
		showTextDialog("Inventory", contents);
	}

	/**
	 * Display the character statuses message in a new window
	 * @param status status string
	 */
	public void showStatus(String status) {
		showTextDialog("Character status", status);
	}

	/**
	 * Display the brew creation screen
	 * @param player player name
	 * @param enemy enemy name
	 * @param inventoryItems string list of inventory items
	 * @param brewIngredients string list of ingredients
	 */
	public void showBrewDialog(String player, String enemy,List<String> inventoryItems, List<String> brewIngredients) {
		brewDialog = new JDialog(frame, "Brew a potion", true);
		brewDialog.setDefaultCloseOperation(JDialog.DO_NOTHING_ON_CLOSE);
		brewDialog.setLayout(new BorderLayout(12, 12));
		brewDialog.getRootPane().setBorder(BorderFactory.createEmptyBorder(14, 14, 14, 14));

		inventoryModel = new DefaultListModel<>();
		brewModel = new DefaultListModel<>();
		JList<String> inventoryList = new JList<>(inventoryModel);
		JList<String> brewList = new JList<>(brewModel);
		inventoryList.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
		brewList.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
		inventoryList.addListSelectionListener(event -> {
			if (!event.getValueIsAdjusting() && inventoryList.getSelectedIndex() >= 0
					&& actions != null) {
				actions.addIngredient(inventoryList.getSelectedIndex());
			}
		});
		brewList.addListSelectionListener(event -> {
			if (!event.getValueIsAdjusting() && brewList.getSelectedIndex() >= 0
					&& actions != null) {
				actions.removeIngredient(brewList.getSelectedIndex());
			}
		});
		updateBrewLists(inventoryItems, brewIngredients);

		JPanel lists = new JPanel(new GridLayout(1, 2, 12, 0));
		lists.add(listPanel("Click an ingredient to add it", inventoryList));
		lists.add(listPanel("Click an ingredient to return it", brewList));
		brewDialog.add(lists, BorderLayout.CENTER);

		JPanel controls = new JPanel(new GridLayout(1, 2, 8, 0));
		JButton throwButton = styledButton("Throw potion");
		JButton cancelButton = new JButton("Cancel");
		throwButton.addActionListener(event -> {
			Object[] targets = {player, enemy};
			int target = JOptionPane.showOptionDialog(brewDialog, "Choose a target:",
					"Throw potion", JOptionPane.DEFAULT_OPTION, JOptionPane.QUESTION_MESSAGE,
					null, targets, enemy);
			if (target >= 0 && actions != null) {
				actions.throwPotion(target == 0);
			}
		});
		cancelButton.addActionListener(event -> {
			if (actions != null) {
				actions.cancelBrew();
			}
		});
		controls.add(throwButton);
		controls.add(cancelButton);
		brewDialog.add(controls, BorderLayout.SOUTH);
		brewDialog.setSize(620, 340);
		brewDialog.setLocationRelativeTo(frame);
		brewDialog.setVisible(true);
	}

	/**
	 * Refreshes the inventory and ingredients lists in the brew creation screen
	 * @param inventoryItems string list of inventory items
	 * @param brewIngredients string list of ingredients
	 */
	public void updateBrewLists(List<String> inventoryItems, List<String> brewIngredients) {
		if (inventoryModel == null || brewModel == null) {
			return;
		}
		inventoryModel.clear();
		for (String item : inventoryItems) {
			inventoryModel.addElement(item);
		}
		brewModel.clear();
		for (String ingredient : brewIngredients) {
			brewModel.addElement(ingredient);
		}
	}

	/**
	 * Destroy and close the brew creation screen
	 */
	public void closeBrewDialog() {
		if (brewDialog != null) {
			brewDialog.dispose();
			brewDialog = null;
			inventoryModel = null;
			brewModel = null;
		}
	}

	/**
	 * Construct the title screen
	 * @return Panel
	 */
	private JPanel createTitleScreen() {
		JPanel root = new JPanel(new BorderLayout());
		root.setBackground(BACKGROUND);
		root.setBorder(BorderFactory.createEmptyBorder(60, 90, 60, 90));

		JPanel content = new JPanel(new GridLayout(0, 1, 0, 18));
		content.setOpaque(false);
		JLabel title = new JLabel("THE ALCHEMIST", SwingConstants.CENTER);
		title.setForeground(ACCENT);
		title.setFont(new Font(Font.SERIF, Font.BOLD, 38));

		JLabel nameLabel = new JLabel("Type your name in the field below and then begin!",
				SwingConstants.CENTER);
		nameLabel.setForeground(TEXT);
		nameField.setHorizontalAlignment(SwingConstants.CENTER);
		nameField.setFont(new Font(Font.SANS_SERIF, Font.PLAIN, 16));

		JButton playButton = styledButton("Begin adventure");
		playButton.addActionListener(event -> {
			if (actions != null) {
				actions.startGame(getEnteredPlayerName());
			}
		});

		content.add(title);
		content.add(nameLabel);
		content.add(nameField);
		content.add(playButton);
		root.add(content, BorderLayout.CENTER);
		return root;
	}

	/**
	 * Construct the location overview
	 * @return Panel
	 */
	private JPanel createLocationScreen() {
		JPanel root = new JPanel(new BorderLayout(18, 18));
		root.setBackground(BACKGROUND);
		root.setBorder(BorderFactory.createEmptyBorder(42, 48, 42, 48));

		locationName.setForeground(ACCENT);
		locationName.setFont(new Font(Font.SERIF, Font.BOLD, 30));
		root.add(locationName, BorderLayout.NORTH);

		locationDescription.setEditable(false);
		locationDescription.setLineWrap(true);
		locationDescription.setWrapStyleWord(true);
		locationDescription.setOpaque(false);
		locationDescription.setForeground(TEXT);
		locationDescription.setFont(new Font(Font.SANS_SERIF, Font.PLAIN, 18));
		locationDescription.setBorder(BorderFactory.createEmptyBorder(18, 24, 18, 24));
		root.add(locationDescription, BorderLayout.CENTER);

		JPanel actionsPanel = new JPanel(new GridLayout(1, 3, 14, 0));
		actionsPanel.setOpaque(false);
		JButton scavengeButton = styledButton("Scavenge");
		JButton inventoryButton = styledButton("Inventory");
		JButton fightButton = styledButton("Fight");
		JButton travelButton = styledButton("Travel");
		scavengeButton.addActionListener(event -> {
			if (actions != null) {
				actions.scavenge();
			}
		});
		inventoryButton.addActionListener(event -> {
			if (actions != null) {
				actions.showInventory();
			}
		});
		fightButton.addActionListener(event -> {
			if (actions != null) {
				actions.startEncounter();
			}
		});
		travelButton.addActionListener(event -> {
			if (actions != null) {
				actions.travel();
			}
		});
		actionsPanel.add(scavengeButton);
		actionsPanel.add(inventoryButton);
		actionsPanel.add(fightButton);
		actionsPanel.add(travelButton);
		root.add(actionsPanel, BorderLayout.SOUTH);
		return root;
	}

	/**
	 * Construct the Battle View
	 * @return Panel
	 */
	private JPanel createBattleScreen() {
		JPanel root = new JPanel(new BorderLayout(18, 18));
		root.setBackground(BACKGROUND);
		root.setBorder(BorderFactory.createEmptyBorder(24, 28, 24, 28));

		battleHeading.setForeground(ACCENT);
		battleHeading.setFont(new Font(Font.SERIF, Font.BOLD, 26));
		root.add(battleHeading, BorderLayout.NORTH);

		JPanel combatants = new JPanel(new GridLayout(1, 2, 18, 0));
		combatants.setOpaque(false);
		combatants.add(createCombatantPanel(playerName, playerHealth, playerHealthBar));
		combatants.add(createCombatantPanel(enemyName, enemyHealth, enemyHealthBar));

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

		JPanel actionsPanel = new JPanel(new GridLayout(1, 4, 10, 0));
		actionsPanel.setOpaque(false);
		brewButton.addActionListener(event -> {
			if (actions != null) {
				actions.brewPotion();
			}
		});
		inventoryButton.addActionListener(event -> {
			if (actions != null) {
				actions.showInventory();
			}
		});
		statusButton.addActionListener(event -> {
			if (actions != null) {
				actions.showStatus();
			}
		});
		leaveButton.addActionListener(event -> {
			if (actions == null) {
				return;
			}
			if (battleComplete) {
				actions.battleComplete();
				return;
			}
			if (JOptionPane.showConfirmDialog(frame,
					"Leave this encounter? Your progress in this battle will be lost.",
					"Leave battle", JOptionPane.YES_NO_OPTION) == JOptionPane.YES_OPTION) {
				actions.leaveBattle();
			}
		});
		actionsPanel.add(brewButton);
		actionsPanel.add(inventoryButton);
		actionsPanel.add(statusButton);
		actionsPanel.add(leaveButton);
		root.add(actionsPanel, BorderLayout.SOUTH);
		return root;
	}

	/**
	 * Construct the Combatant Panel
	 */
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

	/**
	 * Construct a styled button
	 * @param text the text to display in the button
	 * @return Button
	 */
	private JButton styledButton(String text) {
		JButton button = new JButton(text);
		button.setFont(new Font(Font.SANS_SERIF, Font.BOLD, 15));
		button.setForeground(BACKGROUND);
		button.setBackground(ACCENT);
		button.setFocusPainted(false);
		button.setPreferredSize(new Dimension(190, 44));
		return button;
	}

	/**
	 * Construct a list panel
	 * @param title Label of the pannel
	 * @param list List of strings
	 * @return List Panel
	 */
	private JPanel listPanel(String title, JList<String> list) {
		JPanel panel = new JPanel(new BorderLayout(0, 6));
		panel.add(new JLabel(title), BorderLayout.NORTH);
		panel.add(new JScrollPane(list), BorderLayout.CENTER);
		return panel;
	}

	/**
	 * Set status display
	 * @param label effects label
	 * @param bar health bar
	 * @param current current health amount
	 * @param maximum maximum health amount
	 * @param effects String list of effects
	 */
	private void setHealth(JLabel label, JProgressBar bar, int current, int maximum, String effects) {
		label.setText(effects);
		bar.setMaximum(maximum);
		bar.setValue(Math.max(0, Math.min(current, maximum)));
		bar.setString(current + " / " + maximum);
	}

	/**
	 * Construct Text Dialog
	 * @param title title of the window
	 * @param text text within the window
	 */
	private void showTextDialog(String title, String text) {
		JTextArea details = new JTextArea(text, 12, 34);
		details.setEditable(false);
		details.setLineWrap(true);
		details.setWrapStyleWord(true);
		details.setCaretPosition(0);
		JOptionPane.showMessageDialog(frame, new JScrollPane(details), title,JOptionPane.INFORMATION_MESSAGE);
	}
}
