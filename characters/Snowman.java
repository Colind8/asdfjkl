package characters;

import effects.DexterEffect;
import items.Item;

/**
 * 
 * Snowman enemy
 */
public class Snowman extends Enemy {
	/**
	 * Creates the enemy
	 * @param name The name of the character
	 * @param desc The description of the character
	 * @param _a The HP the character starts with
	 * @param _b the DF the character starts with
	 * @param xp the XP the character starts with
	 * @param lv the LV the character starts with
	 */
	public Snowman(String name, String desc, int _a, int _b, int xp, int lv) {
		super(name, desc, _a, _b, xp, lv);
		set_damage(1);
		set_special_chance(50);
		add_immunity("Chilly");
		add_drop(new Item("Snowball","It's cold",3,-1,new DexterEffect("Chilly", "chilled", 2, -3)));
	}

	@Override
	public Snowman copy_for_encounter() {
		Snowman copy = new Snowman(get_name(), get_desc(), get_max_hp(), get_max_df(), get_xp(), get_lv());
		//copy_drops_to(copy);
		//copy_immunities_to(copy);
		return copy;
	}

	/**	(non-Javadoc)
	 * Apply attack
	 * @see characters.Enemy#attack(characters.Character)
	 */
	public String attack(Character character) {
		character.add_effect(new DexterEffect("Chilly", "chilled", 2, -3));
		return character.get_name() + " has been chilled!";
	}
}
