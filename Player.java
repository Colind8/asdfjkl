import Map.*;

/**
 * 
 * holds critical player info. Used to store important data used for the entire game, like the inventory.
 */
public class Player {
	private int xp;
	private int lv;
	private Location current_location;
	private String name;
	Inventory inventory = new Inventory();

	/**
	 * Creates the player object
	 * @param a player name
	 */
	public Player(String a) {
		xp = 0;
		lv = 0;
		name = a;
	}

	/**
	 * The player's name
	 * @return name
	 */
	public String get_name() {
		return name;
	}

	/**
	 * The player's xp
	 * @return xp
	 */
	public int get_xp() {
		return xp;
	}

	/**
	 * The amount of xp the player needs to level up
	 * @return max xp
	 */
	public int get_max_xp() {
		return 100 + (100 * lv);
	}

	/**
	 * The player's level
	 * @return lv
	 */
	public int get_lv() {
		return lv;
	}

	/**
	 * The player's max hp (caculated from level)
	 * @return max_hp
	 */
	public int get_max_hp() {
		return (10 + (lv * 2));
	}

	/**
	 * The player's max defense (calculated from level)
	 * @return max_df
	 */
	public int get_df() {
		return ((lv * 2));
	}

	/**
	 * Returns the player's inventory
	 * @return inventory
	 */
	public Inventory get_inventory() {
		return inventory;
	}

	/**
	 * Adds the amount of xp to the player's xp
	 * @param amount of xp to add
	 */
	public void add_xp(int amount) {
		xp += amount;
	}

	/**
	 * Convert xp to levels if the amount suffices.
	 * @return Level Up reward string
	 */
	public String level_up() {
		int old_level = lv;
		int old_hp = get_max_hp();
		int old_df = get_df();
		String str = "";
		while (xp >= get_max_xp()) {
			xp -= get_max_xp();
			lv++;
		}
		if (lv - old_level == 1) {
			str += "Leveled up!";
		} else {
			str += "Leveled up " + (lv - old_level) + " times!";
		}
		str += "\n\n hp: " + old_hp + " -> " + get_max_hp();
		str += "\n df: " + old_df + " -> " + get_df();
		return str;
	}

	/**
	 * Changes the current location
	 * @param location to replace location with
	 */
	public void set_location(Location location) {
		current_location = location;
	}

	/**
	 * Returns the current location
	 * @return location
	 */
	public Location get_location() {
		return current_location;
	}
}
