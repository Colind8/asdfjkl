package characters;
import java.util.ArrayList;
import items.Item;

/**
 * 
 * Enemy class that defines the aspects of enemies including their attacks and drops.
 */
public abstract class Enemy extends Character {
	private ArrayList<Item> drops = new ArrayList<Item>();
	private int special_chance;

	/**
	 * Creates the enemy
	 * @param name The name of the character
	 * @param desc The description of the character
	 * @param _a The HP the character starts with
	 * @param _b the DF the character starts with
	 * @param xp the XP the character starts with
	 * @param lv the LV the character starts with
	 */
	public Enemy(String name, String desc, int _a, int _b, int xp, int lv) {
		super(name, desc, _a, _b, xp, lv);
		set_special_chance(0);
	}

	/**
	 * Adds the item to their drops list. (items received when enemy is killed)
	 * @param item The item to add
	 */
	public void add_drop(Item item) {
		drops.add(item);
	}

	/**
	 * Return the amount of drops in the drops list
	 * @return int
	 */
	public int get_drops_size() {
		return drops.size();
	}

	/**
	 * Return the item drop at the index
	 * @param index of drop list
	 * @return item
	 */
	public Item get_drop(int index) {
		return drops.get(index);
	}

	/**
	 * Moves drops to a copy
	 * @param copy enemy copy
	 */
	protected void copy_drops_to(Enemy copy) {
		for (Item drop : drops) {
			copy.add_drop(drop.copy());
		}
	}

	/**
	 * Creates a fresh copy for a new encounter.
	 * @return enemy with its starting stats
	 */
	public abstract Enemy copy_for_encounter();

	/**
	 * Special attack that's performed if the special chance is rolled
	 * @param character character to apply attack to
	 * @return Special Attack message
	 */
	public abstract String attack(Character character);

	/**
	 * set chance out of 100 for special attack to land.
	 * @param chance out of 100
	 */
	public void set_special_chance(int chance) {
		special_chance = chance;
	}

	/**
	 * Return the special chance out of 100 for a special attack to land.
	 * @return int
	 */
	public int get_special_chance() {
		return special_chance;
	}
}
