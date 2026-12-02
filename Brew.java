import java.util.ArrayList;
import effects.*;
import characters.Character;
import items.*;

/**
 * 
 * Potion creation management system
 */
public class Brew {
	private Inventory inventory;
	private ArrayList<Item> ingredients = new ArrayList<Item>();
	private int flat_damage;

	/**
	 * Construct new Brew
	 * @param inventory reference to player inventory
	 */
	public Brew(Inventory inventory) {
		this.inventory = inventory;
		flat_damage = 1;
	}

	/**
	 * Add item from inventory to the ingredients
	 * @param index of the item in the inventory
	 */
	public void add_ingredient(int index) {
		if (inventory.get_item(index).get_amount() > 0) {
			Item inv = inventory.get_item(index);
			if (inv.get_type() == -1) {
				ingredients.add(new Item(inv.get_name(), inv.get_desc(), 1, -1,
						inv.get_effect().copy()));
			} else {
				ingredients.add(new Item(inv.get_name(), inv.get_desc(), 1, inv.get_type(), inv.get_flat_increase()));
			}
			
			inventory.get_item(index).change_amount(-1);
		}
	}
	
	/**
	 * Remove item from ingredients and add it back to inventory.
	 * @param index of the ingredient
	 */
	public void remove_ingredient(int index) {
		inventory.add_item(ingredients.get(index));
		ingredients.remove(index);
	}

	/**
	 * Get the flat damage.
	 * @return flat_damage
	 */
	public int get_flat() {
		return flat_damage;
	}

	/**
	 * Get the effect at the ingredients' index
	 * @param index of the ingredient
	 * @return Effect
	 */
	public Effect get_effect(int index) {
		return ingredients.get(index).get_effect();
	}

	/**
	 * Returns the ingredient at the index' name
	 * @param index of the ingredient
	 * @return item name
	 */
	public String get_ingredient_name(int index) {
		return ingredients.get(index).get_name();
	}

	/**
	 * Returns the size of the ingredients list
	 * @return int
	 */
	public int get_ingredients_size() {
		return ingredients.size();
	}

	/**
	 * Returns a single-line string of all the ingredients
	 * @return String
	 */
	public String get_ingredients_info() {
		String str = "Ingredients added: ";
		if (get_ingredients_size() == 0) {
			return "[No ingredients added yet]";
		}
		for (int i = 0; i < get_ingredients_size(); i++) {
			str += get_ingredient_name(i);
			if (i != get_ingredients_size() - 1) {
				str += ", ";
			}
		}
		return str;
	}

	/**
	 * Returns a multi-line list of all the ingredients
	 * @return String
	 */
	public String get_ingredients_list() {
		String str = "Ingredients: ";
		if (get_ingredients_size() == 0) {
			return "[No ingredients added yet]";
		}
		for (int i = 0; i < get_ingredients_size(); i++) {
			str += i + ". " + get_ingredient_name(i);
			str += "\n";
		}
		return str;
	}

	/**
	 * Add all the effects of the potion to the character
	 * @param character character object
	 */
	public void apply(Character character) {
		for (int i = 0; i < ingredients.size(); i++) {
			switch (ingredients.get(i).get_type()) {
				case -1: // apply affect
					boolean immune = false;
					for (int j = 0; j < character.get_immunities_size(); j++) {
						if (get_effect(i).get_name() == character.get_immunity(j)) {
							immune = true;
						}
					}
					if (!immune) {
						character.add_effect(get_effect(i));
					}
					break;
				case 0: // apply flat damage
					flat_damage += ingredients.get(i).get_flat_increase();
					break;
			}			
		}
		if (character.get_desc() != "It's you!") {
			character.take_damage(get_flat());
		}
	}
}
