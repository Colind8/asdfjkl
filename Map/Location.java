package Map;
import java.util.ArrayList;

import items.Item;
import characters.Enemy;

public class Location {
	private String name;
	private String desc;
	private ArrayList<Item> scavengable_items = new ArrayList<Item>();
	private ArrayList<Enemy> findable_enemies = new ArrayList<Enemy>();
	private ArrayList<Location> connecting_worlds = new ArrayList<Location>();

	public Location(String name, String desc) {
		this.name = name;
		this.desc = desc;
	}

	/**
	 * Add a connection between two locations
	 * @param location
	 */
	public void add_connection(Location location) {
		connecting_worlds.add(location);
	}

	/**
	 * Add an enemy to the potential findable enemies
	 * @param enemy
	 */
	public void add_enemy(Enemy enemy) {
		findable_enemies.add(enemy);
	}

	/**
	 * Add an item to the potential scavengable items
	 * @param item
	 */
	public void add_item(Item item) {
		scavengable_items.add(item);
	}

	/**
	 * Get the name of the location
	 * @return name
	 */
	public String get_name() {
		return name;
	}

	/**
	 * Get the description of the location
	 * @return desc
	 */
	public String get_desc() {
		return desc;
	}

	public int get_total_connections() {
		return connecting_worlds.size();
	}

	public Location get_connection(int index) {
		return connecting_worlds.get(index);
	}

	/**
	 * Return a random item from the scavengable items list. If there are no items, return null.
	 * @return Item
	 */
	public Item scavenge() {
		if (scavengable_items.size() > 0) {
			int index = (int)(Math.random() * scavengable_items.size());
			return scavengable_items.get(index).copy();
		} else {
			return null;
		}
	}

	/**
	 * Returns a fresh random enemy for an encounter, or null when none are available.
	 * @return enemy selected for the encounter
	 */
	public Enemy initiate_fight() {
		if (findable_enemies.size() > 0) {
			int index = (int)(Math.random() * findable_enemies.size());
			return findable_enemies.get(index).copy_for_encounter();
		}
		return null;
	}
}
