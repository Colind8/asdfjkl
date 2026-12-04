import characters.Enemy;
import items.Item;
import Map.Greenly;
import Map.JamesTown;
import Map.JamesTownFountain;
import Map.Location;
import Map.Snowland;
import java.util.ArrayList;
import java.util.List;
import javax.swing.JFrame;
import javax.swing.SwingUtilities;

/**
 * Creates the game data and initiates all the core functions of the game.
 */
public class Game {
	private MainMenuGUI gui;
	private Player player;
	private Battle battle;
	private Brew activeBrew;

	/**
	 * The main class
	 * @param args java arguments unused
	 */
	public static void main(String[] args) {
		SwingUtilities.invokeLater(() -> new Game().showWindow());
	}

	/**
	 * Creates the Window to display the game
	 */
	private void showWindow() {
		JFrame frame = new JFrame();
		gui = new MainMenuGUI(frame);
		gui.setActions(new GuiActions());
		frame.setVisible(true);
	}

	/**
	 * Starts the game by creating the player object and displaying the location overview.
	 * @param playerName created on the title screen
	 */
	private void startGame(String playerName) {
		String name = playerName.isEmpty() ? "Alchemist" : playerName;
		player = new Player(name);
		//addStartingItems(player.get_inventory());

		Location greenly = new Greenly();
		Location snowland = new Snowland();
		Location jamestown = new JamesTown();
		Location jamestownfountain = new JamesTownFountain();
		greenly.add_connection(snowland);
		greenly.add_connection(jamestown);
		jamestown.add_connection(greenly);
		jamestown.add_connection(jamestownfountain);
		jamestownfountain.add_connection(jamestown);
		snowland.add_connection(greenly);
		player.set_location(greenly);

		showLocationOverview();
	}

	/**
	 * Displays the Location overview
	 */
	private void showLocationOverview() {
		Location location = player.get_location();
		gui.showLocationOverview(location.get_name(), location.get_desc());
	}

	/**
	 * Adds a random resource to the player's inventory.
	 */
	private void scavenge() {
		Location location = player.get_location();
		Item item = location.scavenge();
		if (item == null) {
			gui.showMessage("Scavenge", "You found nothing here.");
			return;
		}
		player.get_inventory().add_item(item);
		gui.showMessage("Scavenged", "You found " + item.get_item_info_string() + ".");
	}

	/**
	 * Inititates the travel menu to move to a different location.
	 */
	private void travel() {
		Location location = player.get_location();
		List<String> destinations = new ArrayList<>();
		for (int i = 0; i < location.get_total_connections(); i++) {
			destinations.add(location.get_connection(i).get_name());
		}
		if (destinations.isEmpty()) {
			gui.showMessage("Travel", "There are no connected locations to travel to.");
			return;
		}
		int destinationIndex = gui.chooseTravelDestination(destinations);
		if (destinationIndex >= 0 && destinationIndex < location.get_total_connections()) {
			player.set_location(location.get_connection(destinationIndex));
			showLocationOverview();
		}
	}

	/**
	 * Begins an encounter with a random enemy.
	 */
	private void startEncounter() {
		Location location = player.get_location();
		Enemy enemy = location.initiate_fight();
		if (enemy == null) {
			gui.showMessage("Fight", "There are no enemies in this location.");
			return;
		}

		battle = new Battle(player, new SwingMenu());
		battle.add_enemy(enemy);
		gui.showBattle(player.get_name());
		gui.appendBattleLog("A wild " + enemy.get_name()
				+ " appears. Brew ingredients into a potion and choose a target.");
		refreshBattleView();
		battle.start_battle();
	}

	/**
	 * Opens the brew menu to start the creation of a potion.
	 * @param brew
	 */
	private void beginBrew(Brew brew) {
		activeBrew = brew;
		gui.setBattleActionsEnabled(false);
		gui.showBrewDialog(battle.get_player().get_name(),battle.get_enemy(0).get_name(), inventoryItems(), brewItems());
	}

	/**
	 * Adds an ingredient from your inventory to your brew.
	 * @param index the index of the ingredient
	 */
	private void addIngredient(int index) {
		activeBrew.add_ingredient(index);
		player.get_inventory().check_empty(index);
		updateBrewDialog();
		refreshBattleView();
	}

	/**
	 * Removes an ingredient from your brew back to your inventory.
	 * @param index the index of the ingredient
	 */
	private void removeIngredient(int index) {
		activeBrew.remove_ingredient(index);
		updateBrewDialog();
		refreshBattleView();
	}

	/**
	 * The player applies the brew to either the enemy or themself.
	 * @param targeting_player true if the player is receiving the potion's effects.
	 */
	private void throwPotion(boolean targeting_player) {
		if (targeting_player) {
			activeBrew.apply(battle.get_player());
			gui.appendBattleLog(battle.get_player().get_name() + " pours a potion on themself.");
		} else {
			activeBrew.apply(battle.get_enemy(0));
			gui.appendBattleLog(battle.get_player().get_name() + " throws a potion at " + battle.get_enemy(0).get_name() + ".");
		}
		activeBrew = null;
		gui.closeBrewDialog();
		refreshBattleView();
		battle.end_turn();
	}

	/**
	 * The brew is cancelled and the brewing menu is closed.
	 */
	private void cancelBrew() {
		for (int i = activeBrew.get_ingredients_size() - 1; i >= 0; i--) {
			activeBrew.remove_ingredient(i);
		}
		activeBrew = null;
		gui.closeBrewDialog();
		gui.setBattleActionsEnabled(true);
		refreshBattleView();
	}

	/**
	 * Displays the inventory in a new window.
	 */
	private void showInventory() {
		gui.showInventory(player.get_inventory().print_inventory());
	}

	/**
	 * Displays the status of the player and enemies
	 */
	private void showStatus() {
		String status = battle.get_player_status() + "\n" + battle.get_enemy_status(0);
		gui.showStatus(status);
	}

	/**
	 * Goes back to the Location Overview
	 */
	private void leaveBattle() {
		activeBrew = null;
		battle = null;
		showLocationOverview();
	}

	/**
	 * Goes back to the Location Overview
	 */
	private void returnToLocation() {
		activeBrew = null;
		battle = null;
		showLocationOverview();
	}

	/**
	 * Refreshes the brew window
	 */
	private void updateBrewDialog() {
		gui.updateBrewLists(inventoryItems(), brewItems());
	}

	/**
	 * Return a list of items in the inventory
	 * @return items
	 */
	private List<String> inventoryItems() {
		List<String> items = new ArrayList<>();
		Inventory inventory = player.get_inventory();
		for (int i = 0; i < inventory.get_size(); i++) {
			items.add(inventory.get_item(i).get_item_info_string());
		}
		return items;
	}

	/**
	 * Return a list of items in a brew
	 * @return items
	 */
	private List<String> brewItems() {
		List<String> ingredients = new ArrayList<>();
		for (int i = 0; i < activeBrew.get_ingredients_size(); i++) {
			ingredients.add(activeBrew.get_ingredient_name(i));
		}
		return ingredients;
	}

	/**
	 * Refreshes the Battle View to display the correct values.
	 */
	private void refreshBattleView() {
		if (battle == null) {
			return;
		}
		gui.updateCombatants(
			battle.get_player().get_name(),
			battle.get_player().get_hp(),
			battle.get_player().get_max_hp(),
			battle.get_enemy(0).get_name(),
			battle.get_enemy(0).get_hp(),
			battle.get_enemy(0).get_max_hp(),
			battle.get_player().get_effects_list(),
			battle.get_enemy(0).get_effects_list()
		);
	}

	/**
	 * 
	 * GuiActions implements the MainMenuGUI Interface actions by assigning every interactable GUI component to a method of Main.
	 */
	private class GuiActions implements MainMenuGUI.Actions {
		/**		(non-Javadoc)
		 * onclick of begin adventure button.
		 * 
		 * Starts the game with the chosen player name.
		 * @see MainMenuGUI.Actions#startGame(java.lang.String)
		 */
		@Override
		public void startGame(String playerName) {
			Game.this.startGame(playerName);
		}

		/**		(non-Javadoc)
		 * onclick of the scavenge button.
		 * 
		 * Adds a random item to the player's inventory
		 * @see MainMenuGUI.Actions#scavenge()
		 */
		@Override
		public void scavenge() {
			Game.this.scavenge();
		}

		/**		(non-Javadoc)
		 * Onclick of the fight button.
		 * 
		 * Begins a fight.
		 * @see MainMenuGUI.Actions#startEncounter()
		 */
		@Override
		public void startEncounter() {
			Game.this.startEncounter();
		}

		/**		(non-Javadoc)
		 * Onclick of the travel button.
		 * 
		 * Opens the travel menu.
		 * @see MainMenuGUI.Actions#travel()
		 */
		@Override
		public void travel() {
			Game.this.travel();
		}

		/**		(non-Javadoc)
		 * Onclick of the leave battle button (after winning).
		 * 
		 * Goes back to the location overview.
		 * @see MainMenuGUI.Actions#battleComplete()
		 */
		@Override
		public void battleComplete() {
			Game.this.returnToLocation();
		}

		/**		(non-Javadoc)
		 * Onclick of the brew potion button.
		 * 
		 * Opens the brew menu.
		 * @see MainMenuGUI.Actions#brewPotion()
		 */
		@Override
		public void brewPotion() {
			battle.begin_brew();
		}

		/**		(non-Javadoc)
		 * Onclick of the Inventory button.
		 * 
		 * Opens the Inventory.
		 * @see MainMenuGUI.Actions#showInventory()
		 */
		@Override
		public void showInventory() {
			Game.this.showInventory();
		}

		/**		(non-Javadoc)
		 * Onclick of the Status button.
		 * 
		 * Opens the status display.
		 * @see MainMenuGUI.Actions#showStatus()
		 */
		@Override
		public void showStatus() {
			Game.this.showStatus();
		}

		/**		(non-Javadoc)
		 * Onclick of the leave battle button.
		 * 
		 * Goes back to the location overview.
		 * @see MainMenuGUI.Actions#leaveBattle()
		 */
		@Override
		public void leaveBattle() {
			Game.this.leaveBattle();
		}

		/**		(non-Javadoc)
		 * Onclick of an item in the inventory on the brew menu.
		 * 
		 * Moves ingredient to the brew.
		 * @see MainMenuGUI.Actions#addIngredient(int)
		 */
		@Override
		public void addIngredient(int index) {
			Game.this.addIngredient(index);
		}

		/**		(non-Javadoc)
		 * Onclick of an item in the brew on the brew menu.
		 * 
		 * Moves ingredient to the inventory.
		 * @see MainMenuGUI.Actions#removeIngredient(int)
		 */
		@Override
		public void removeIngredient(int index) {
			Game.this.removeIngredient(index);
		}

		/**		(non-Javadoc)
		 * Onclick of the character in the throw potion menu.
		 * 
		 * Throws the created brew at the selected character.
		 * @see MainMenuGUI.Actions#throwPotion(boolean)
		 */
		@Override
		public void throwPotion(boolean targetPlayer) {
			Game.this.throwPotion(targetPlayer);
		}

		/**		(non-Javadoc)
		 * Onclick of the cancel brew button.
		 * 
		 * Closes the brew menu.
		 * @see MainMenuGUI.Actions#cancelBrew()
		 */
		@Override
		public void cancelBrew() {
			Game.this.cancelBrew();
		}
	}

	/**
	 * 
	 * Translates code from Menu (console-based implementation) into Swing GUI methods
	 */
	private class SwingMenu extends Menu {
		/**		(non-Javadoc)
		 * 
		 * @see Menu#battle_player_menu(Battle)
		 */
		@Override
		public void battle_player_menu(Battle currentBattle) {
			refreshBattleView();
			gui.setBattleActionsEnabled(true);
		}

		/**		(non-Javadoc)
		 * 
		 * @see Menu#battle_brew_menu(Battle, Brew)
		 */
		@Override
		public void battle_brew_menu(Battle currentBattle, Brew brew) {
			beginBrew(brew);
		}

		/**		(non-Javadoc)
		 * 
		 * @see Menu#battle_player_ready(java.lang.String)
		 */
		@Override
		public void battle_player_ready(String name) {
			gui.appendBattleLog(name + "'s turn!");
			refreshBattleView();
		}

		/**		(non-Javadoc)
		 * 
		 * @see Menu#battle_player_effect(java.lang.String)
		 */
		@Override
		public void battle_player_effect(String effects) {
			if (!effects.isEmpty()) {
				gui.appendBattleLog(effects);
			}
			refreshBattleView();
		}

		/**		(non-Javadoc)
		 * 
		 * @see Menu#battle_enemy_ready(java.lang.String)
		 */
		@Override
		public void battle_enemy_ready(String name) {
			gui.appendBattleLog(name + "'s turn!");
			refreshBattleView();
		}

		/**		(non-Javadoc)
		 * 
		 * @see Menu#battle_enemy_effect(java.lang.String)
		 */
		@Override
		public void battle_enemy_effect(String effects) {
			if (!effects.isEmpty()) {
				gui.appendBattleLog(effects);
			}
			refreshBattleView();
		}

		/**		(non-Javadoc)
		 * 
		 * @see Menu#battle_enemy_attack(java.lang.String, int)
		 */
		@Override
		public void battle_enemy_attack(String name, int damage) {
			gui.appendBattleLog(name + " dealt " + damage + " damage.");
			refreshBattleView();
		}

		/**		(non-Javadoc)
		 * 
		 * @see Menu#battle_enemy_miss(java.lang.String, int)
		 */
		@Override
		public void battle_enemy_miss(String enemy, int roll, int dex) {
			gui.appendBattleLog(enemy + "'s attack missed! (" + roll + " > " + dex + ")");
			refreshBattleView();
		}

		/**		(non-Javadoc)
		 * 
		 * @see Menu#battle_enemy_special(java.lang.String)
		 */
		@Override
		public void battle_enemy_special(String message) {
			if (message != "null") {
				gui.appendBattleLog(message);
			}
			refreshBattleView();
		}

		/**		(non-Javadoc)
		 * 
		 * @see Menu#battle_over_playerwins(java.lang.String)
		 */
		@Override
		public void battle_over_playerwins(String name) {
			refreshBattleView();
			String winnings = battle.earn_winnings();
			gui.showBattleResult("Battle complete! " + name + " wins!\n\nWinnings:\n" + winnings);
		}

		/**		(non-Javadoc)
		 * 
		 * @see Menu#battle_over_playerloses(java.lang.String)
		 */
		@Override
		public void battle_over_playerloses(String name) {
			refreshBattleView();
			gui.showBattleResult("Battle over. " + name + " has died!");
		}
	}
}
