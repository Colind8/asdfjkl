package characters;
import effects.DexterEffect;
import items.Item;
/**
 * 
 * Slime enemy
 */
public class Slime extends Enemy {
	/**
	 * Creates the enemy
	 * @param name The name of the character
	 * @param desc The description of the character
	 * @param _a The HP the character starts with
	 * @param _b the DF the character starts with
	 * @param xp the XP the character starts with
	 * @param lv the LV the character starts with
	 */
	public Slime(String name, String desc, int _a, int _b, int xp, int lv) {
		super(name, desc, _a, _b, xp, lv);
		set_damage(1);
		set_special_chance(20);
		add_drop(new Item("Slimeball","It can make things sticky.",1,-1,new DexterEffect("Slimy", "slimed", 3, -2)));
		add_immunity("Slimy");
	}

	@Override
	public Slime copy_for_encounter() {
		Slime copy = new Slime(get_name(), get_desc(), get_max_hp(), get_max_df(), get_xp(), get_lv());
		//copy_drops_to(copy);
		//copy_immunities_to(copy);
		return copy;
	}

	/**	(non-Javadoc)
	 * Apply attack
	 * @see characters.Enemy#attack(characters.Character)
	 */
	public String attack(Character character) {
		character.add_effect(new DexterEffect("Slimed", "slimed", 3, -2));
		return character.get_name() + " has been slimed!";
	}
}
