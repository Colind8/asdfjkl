package items;
import effects.*;

/**
 * 
 * Holds info about an item
 */
public class Item {
	private String name;
	private String desc;
	private int amount;
	private Effect effect;
	private int flat_increase;
	private int type; // -1 reserved for effect item, 0-3 reserved for flat increases.
	
	/**
	 * Construct new item (effect)
	 * @param name name of the item
	 * @param desc description of the item
	 * @param amount amount of the item
	 * @param type -1: effect, flats 0: damage, 1: health, 2: defense, 3: dexterity
	 */
	public Item(String name, String desc, int amount, int type, Effect effect) {
		this.name = name;
		this.desc = desc;
		this.amount = amount;
		this.effect = effect;
		flat_increase = 0;
		this.type = type;
	}

	/**
	 * Construct new item (flat value increase)
	 * @param name name of the item
	 * @param desc description of the item
	 * @param amount amount of the item
	 * @param flat_increase effect object the item applies
	 * @param flat_type 0: damage, 1: health, 2: defense, 3: dexterity
	 */
	public Item(String name, String desc, int amount, int type, int flat_increase) {
		this.name = name;
		this.desc = desc;
		this.amount = amount;
		this.flat_increase = flat_increase;
		this.type = type;
	}

	/**
	 * Item name
	 * @return name
	 */
	public String get_name() {
		return name;
	}

	/**
	 * Item Description
	 * @return desc
	 */
	public String get_desc() {
		return desc;
	}

	/**
	 * Item effect
	 * @return effect
	 */
	public Effect get_effect() {
		return effect;
	}

	/**
	 * Item amount
	 * @return amount
	 */
	public int get_amount() {
		return amount;
	}

	/**
	 * Return flat amount.
	 * @return int
	 */
	public int get_flat_increase() {
		return flat_increase;
	}

	/**
	 * Return item type. -1: effect, 0: flat damage, 1: flat health, 2: flat defense, 3: flat dexterity
	 * @return int
	 */
	public int get_type() {
		return type;
	}

	/**
	 * Creates an independent copy of this item.
	 * @return copied item
	 */
	public Item copy() {
		if (effect != null) {
			return new Item(name, desc, amount, type, effect.copy());
		}
		return new Item(name, desc, amount, type, flat_increase);
	}

	/**
	 * Item info string
	 * @return "name [amount]: description"
	 */
	public String get_item_info_string() {
		return get_name() + "[" + get_amount() + "]: " + get_desc();
	}

	/**
	 * Changes the amount of the item by a specific amount
	 * @param amount amount to change amount by
	 */
	public void change_amount(int amount) {
		this.amount += amount;
	}
}
