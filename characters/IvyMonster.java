package characters;
import effects.HealingEffect;
import items.Item;
/**
 * 
 * IvyMonster enemy
 */
public class IvyMonster extends Enemy {
	/**
	 * Creates the enemy
	 * @param name The name of the character
	 * @param desc The description of the character
	 * @param _a The HP the character starts with
	 * @param _b the DF the character starts with
	 * @param xp the XP the character starts with
	 * @param lv the LV the character starts with
	 */
	public IvyMonster(String name, String desc, int _a, int _b, int xp, int lv) {
		super(name, desc, _a, _b, xp, lv);
		set_damage(0);
		set_special_chance(100);
		add_drop(new Item("Poison Ivy","It is poisonous!",5,-1,new HealingEffect("Poison", "poisoned", 3, -2)));
		add_immunity("Slimy");
	}

	@Override
	public IvyMonster copy_for_encounter() {
		IvyMonster copy = new IvyMonster(get_name(), get_desc(), get_max_hp(), get_max_df(), get_xp(), get_lv());
		//copy_drops_to(copy);
		//copy_immunities_to(copy);
		return copy;
	}

	/**	(non-Javadoc)
	 * Apply attack
	 * @see characters.Enemy#attack(characters.Character)
	 */
	public String attack(Character character) {
		character.add_effect(new HealingEffect("Poison", "poisoned", 3, -2));
		return character.get_name() + " has been poisoned!";
	}
}
