import characters.Enemy;
import effects.HealingEffect;
import items.Item;
import Map.Greenly;
import Map.Location;
import Map.Snowland;
import java.util.ArrayList;
import java.util.List;
import javax.swing.JFrame;
import javax.swing.SwingUtilities;

/**
 * Creates game data and coordinates the battle model with the Swing interface.
 */
public class Game {
	private MainMenuGUI gui;
	private Player player;
	private Battle battle;
	private Brew activeBrew;

	public static void main(String[] args) {
		SwingUtilities.invokeLater(() -> new Game().showWindow());
	}

	private void showWindow() {
		JFrame frame = new JFrame();
		gui = new MainMenuGUI(frame);
		gui.setActions(new GuiActions());
		frame.setVisible(true);
	}

	private void startGame(String playerName) {
		String name = playerName.isEmpty() ? "Alchemist" : playerName;
		player = new Player(name);
		addStartingItems(player.get_inventory());

		Location greenly = new Greenly();
		Location snowland = new Snowland();
		greenly.add_connection(snowland);
		snowland.add_connection(greenly);
		player.set_location(greenly);

		showLocationOverview();
	}

	private void showLocationOverview() {
		Location location = player.get_location();
		gui.showLocationOverview(location.get_name(), location.get_desc());
	}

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

	private void addStartingItems(Inventory inventory) {
		inventory.add_item(new Item("Roses", "Offer a lovely helping of thorns.", 10,0, 3));
		inventory.add_item(new Item("Daisies", "It has a healing aura to it", 3, -1, new HealingEffect("Healing", "healed", 2, 3)));
		inventory.add_item(new Item("Poison Ivy", "It has an anti-healing aura to it", 3, -1, new HealingEffect("Healing", "poisoned", 5, -1)));
	}

	private void beginBrew(Brew brew) {
		activeBrew = brew;
		gui.setBattleActionsEnabled(false);
		gui.showBrewDialog(battle.get_player().get_name(),
				battle.get_enemy(0).get_name(), inventoryItems(), brewItems());
	}

	private void addIngredient(int index) {
		activeBrew.add_ingredient(index);
		player.get_inventory().check_empty(index);
		updateBrewDialog();
		refreshBattleView();
	}

	private void removeIngredient(int index) {
		activeBrew.remove_ingredient(index);
		updateBrewDialog();
		refreshBattleView();
	}

	private void throwPotion(boolean targetPlayer) {
		if (targetPlayer) {
			activeBrew.apply(battle.get_player());
		} else {
			activeBrew.apply(battle.get_enemy(0));
		}
		gui.appendBattleLog(battle.get_player().get_name() + " throws a potion at "
				+ (targetPlayer ? battle.get_player().get_name() : battle.get_enemy(0).get_name()) + ".");
		activeBrew = null;
		gui.closeBrewDialog();
		refreshBattleView();
		battle.end_turn();
	}

	private void cancelBrew() {
		for (int i = activeBrew.get_ingredients_size() - 1; i >= 0; i--) {
			activeBrew.remove_ingredient(i);
		}
		activeBrew = null;
		gui.closeBrewDialog();
		gui.setBattleActionsEnabled(true);
		refreshBattleView();
	}

	private void showInventory() {
		gui.showInventory(player.get_inventory().print_inventory());
	}

	private void showStatus() {
		String status = battle.get_player_status() + "\n"
				+ battle.get_enemy_status(0);
		gui.showStatus(status);
	}

	private void leaveBattle() {
		activeBrew = null;
		battle = null;
		showLocationOverview();
	}

	private void returnToLocation() {
		activeBrew = null;
		battle = null;
		showLocationOverview();
	}

	private void updateBrewDialog() {
		gui.updateBrewLists(inventoryItems(), brewItems());
	}

	private List<String> inventoryItems() {
		List<String> items = new ArrayList<>();
		Inventory inventory = player.get_inventory();
		for (int i = 0; i < inventory.get_size(); i++) {
			items.add(inventory.get_item(i).get_item_info_string());
		}
		return items;
	}

	private List<String> brewItems() {
		List<String> ingredients = new ArrayList<>();
		for (int i = 0; i < activeBrew.get_ingredients_size(); i++) {
			ingredients.add(activeBrew.get_ingredient_name(i));
		}
		return ingredients;
	}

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
				battle.get_enemy(0).get_max_hp());
	}

	private class GuiActions implements MainMenuGUI.Actions {
		@Override
		public void startGame(String playerName) {
			Game.this.startGame(playerName);
		}

		@Override
		public void scavenge() {
			Game.this.scavenge();
		}

		@Override
		public void startEncounter() {
			Game.this.startEncounter();
		}

		@Override
		public void travel() {
			Game.this.travel();
		}

		@Override
		public void battleComplete() {
			Game.this.returnToLocation();
		}

		@Override
		public void brewPotion() {
			battle.begin_brew();
		}

		@Override
		public void showInventory() {
			Game.this.showInventory();
		}

		@Override
		public void showStatus() {
			Game.this.showStatus();
		}

		@Override
		public void leaveBattle() {
			Game.this.leaveBattle();
		}

		@Override
		public void addIngredient(int index) {
			Game.this.addIngredient(index);
		}

		@Override
		public void removeIngredient(int index) {
			Game.this.removeIngredient(index);
		}

		@Override
		public void throwPotion(boolean targetPlayer) {
			Game.this.throwPotion(targetPlayer);
		}

		@Override
		public void cancelBrew() {
			Game.this.cancelBrew();
		}
	}

	private class SwingMenu extends Menu {
		@Override
		public void battle_player_menu(Battle currentBattle) {
			refreshBattleView();
			gui.setBattleActionsEnabled(true);
		}

		@Override
		public void battle_brew_menu(Battle currentBattle, Brew brew) {
			beginBrew(brew);
		}

		@Override
		public void battle_player_ready(String name) {
			gui.appendBattleLog(name + "'s turn!");
			refreshBattleView();
		}

		@Override
		public void battle_player_effect(String effects) {
			if (!effects.isEmpty()) {
				gui.appendBattleLog(effects);
			}
			refreshBattleView();
		}

		@Override
		public void battle_enemy_ready(String name) {
			gui.appendBattleLog(name + "'s turn!");
			refreshBattleView();
		}

		@Override
		public void battle_enemy_effect(String effects) {
			if (!effects.isEmpty()) {
				gui.appendBattleLog(effects);
			}
			refreshBattleView();
		}

		@Override
		public void battle_enemy_attack(String name, int damage) {
			gui.appendBattleLog(name + " dealt " + damage + " damage.");
			refreshBattleView();
		}

		@Override
		public void battle_over_playerwins(String name) {
			refreshBattleView();
			String winnings = battle.earn_winnings();
			gui.showBattleResult("Battle complete! " + name + " wins!\n\nWinnings:\n" + winnings);
		}

		@Override
		public void battle_over_playerloses(String name) {
			refreshBattleView();
			gui.showBattleResult("Battle over. " + name + " has died!");
		}
	}
}
