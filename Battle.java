import java.util.ArrayList;
import characters.*;
//import items.Item;

/**
 * Controls the battle logic. After being initialized, enemies must be added with add_enemy().
 * 
 */
public class Battle {
	private int turn_index;
	private int turns;
	private ArrayList<Enemy> enemies = new ArrayList<Enemy>(); 
	private PlayerCharacter player;
	private Player data;
	private Menu menu;

	/**
	 * Construct the battle class
	 * @param data player data for player battle object
	 * @param menu the menu object
	 */
	public Battle(Player data, Menu menu) {
		turn_index = 0;
		turns = 0;
		player = new PlayerCharacter(data.get_name(), "It's you!", data.get_max_hp(), data.get_df(), data.get_xp(), data.get_lv());
		this.menu = menu;
		this.data = data;
	}

	/** 
	 * Returns the amount of turns that have passed.
	 * @return turns
	 */
	public int get_turn_count() {
		return turns;
	}

	/**
	 * Get the amount of enemies in the battle
	 * @return enemy count
	 */
	public int get_enemy_count() {
		return enemies.size();
	}

	/**
	 * Returns the enemy at the index
	 * @param index index of enemy
	 * @return enemy object
	 */
	public Enemy get_enemy(int index) {
		return enemies.get(index);
	}

	/**
	 * Return the player object
	 * @return player
	 */
	public PlayerCharacter get_player() {
		return player;
	}

	/**
	 * Returns data object
	 * @return data
	 */
	public Player get_data() {
		return data;
	}

	/**
	 * Return player info string
	 * @return string
	 */
	public String get_player_info() {
		return player.get_name() + " --- " + player.get_hp() + "/" + player.get_max_hp() + "hp";
	}

	/** 
	 * Adds an enemy to the battle.
	 * @param enemy the enemy to add to battle
	 */
	public void add_enemy(Enemy enemy) {
		enemies.add(enemy);
	}

	/**
	 * Ends a turn
	 */
	public void end_turn() {
		player.set_dexterity(20);
		get_enemy(0).set_dexterity(20);
		if (is_all_enemies_dead()) {
			end_battle();
		} else if (player.get_hp() <= 0) {
			end_battle();
		} else if (turn_index == enemies.size()) {
			turns++;
			turn_index = 0;
			start_player_turn();
		} else {
			turn_index++;
			start_enemy_turn();
		}
	}

	/**
	 * Initiates the battle.
	 */
	public void start_battle() {
		start_player_turn();
	}

	/**
	 * Begins the turn of whoever is next.
	 */
	public void start_enemy_turn() {
		if (is_enemy_dead(turn_index - 1)) {
			end_turn();
		} else {
			
			Enemy enemy = get_enemy(turn_index - 1);
			menu.battle_enemy_ready(enemy.get_name());
			String effects_ran = enemy.run_effects();
			menu.battle_enemy_effect(effects_ran);

			int dex_roll = (int)(Math.random() * 20) + 1;
			if (dex_roll <= enemy.get_dex()) { // attack hits
				player.take_damage(enemy.get_dmg());
				menu.battle_enemy_attack(enemy.get_name(), enemy.get_dmg());
				if ((Math.random() * 100) + 1 <= enemy.get_special_chance()) {
					menu.battle_enemy_special(enemy.attack(player));
				}
			} else { // attack misses
				menu.battle_enemy_miss(enemy.get_name(), dex_roll, enemy.get_dex());
			}
			
			end_turn();
		}
	}

	/**
	 * Begins the player's turn
	 */
	public void start_player_turn() {
		menu.battle_player_ready(player.get_name());
		String effects_ran = player.run_effects();
		menu.battle_player_effect(effects_ran);
		menu.battle_player_menu(this);
	}

	/**
	 * Begin brewing
	 */
	public void begin_brew() {
		Brew potion = new Brew(get_data().get_inventory());
		menu.battle_brew_menu(this, potion);
		
	}

	/** Ends the battle */
	public void end_battle() {
		if (player.get_hp() <= 0) {
			menu.battle_over_playerloses(player.get_name());
		} else {
			menu.battle_over_playerwins(player.get_name());
		}
	}

	/**
	 * Returns true if the enemy is dead
	 * @param index Index of the enemy
	 * @return boolean
	 */
	public boolean is_enemy_dead(int index) {
		return (enemies.get(index).get_hp() <= 0);
	}

	/**
	 * Awards the player with XP and items from dead enemies.
	 * 
	 * @return string of winnings
	 */
	public String earn_winnings() {
		String winnings = "";
		for (int i = 0; i < enemies.size(); i++) {
			if (enemies.get(i).get_hp() <= 0) {
				winnings += "From " + enemies.get(i).get_name() + "\n";
				data.add_xp(enemies.get(i).get_xp());
				winnings += " you gained " + enemies.get(i).get_xp() + " xp!\n";
				for (int j = 0; j < enemies.get(i).get_drops_size(); j++) {
					winnings += "+ " + enemies.get(i).get_drop(j).get_name() + "!\n";
					data.get_inventory().add_item(enemies.get(i).get_drop(j));
				}
			}
			winnings += "\n";
		}
		if (data.get_xp() >= data.get_max_xp()) {
			winnings += data.level_up();
		}
		return winnings;
	}

	/**
	 * Returns true if all enemies are dead.
	 * @return boolean
	 */
	public boolean is_all_enemies_dead() {
		boolean check = true;
		for (int i = 0; i < enemies.size(); i++) {
			if (enemies.get(i).get_hp() > 0) {
				check = false;
				break;
			}
		}
		return check;
	}

	/**
	 * Returns a list of all characters participating in battle.
	 * @return String
	 */
	public String get_battle_character_list() {
		String str = "";
		str += "0. " + player.get_name() + " [" + player.get_hp() + "/" + player.get_max_hp() + "hp]\n";
		for(int i = 1; i < enemies.size() + 1; i++) {
			str += i + ". " + enemies.get(i - 1).get_name() + " [" + enemies.get(i - 1).get_hp() + "/" + enemies.get(i - 1).get_max_hp() + "hp]\n";
		}
		return str;
	}

	/**
	 * Returns enemy statistics
	 * @param index index of the enemy
	 * @return string
	 */
	public String get_enemy_status(int index) {
		String str = "";
		str += enemies.get(index).get_name() + "\n";
		str += enemies.get(index).get_desc() + "\n\n";
		str += enemies.get(index).get_dmg() + " damage\n";
		str += enemies.get(index).get_hp() + "/" + enemies.get(index).get_max_hp() + " hp\n\n";
		str += "Current effects: \n";
		for (int i = 0; i < enemies.get(index).get_effects_size(); i++) {
			str += enemies.get(index).get_effect(i).get_effect_info() + "\n";
		}
		return str;
	}

	/**
	 * Return player statistics
	 * @return string
	 */
	public String get_player_status() {
		String str = "";
		str += player.get_name() + "\n";
		str += player.get_desc() + "\n";
		str += player.get_hp() + "/" + player.get_max_hp() + " hp\n";
		str += "Current effects: \n";
		for (int i = 0; i < player.get_effects_size(); i++) {
			str += player.get_effect(i).get_effect_info() + "\n";
		}
		return str;
	}
}
