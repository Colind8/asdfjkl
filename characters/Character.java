package characters;
import effects.*;
import java.util.ArrayList;

/**
 * 
 * Character class for defining all aspects of characters including the player and enemies
 */
public class Character {
	private String name;
	private String desc;
	private int xp, lv;
	private int hp, df;
	private int max_hp;
	private int max_df;
	private int dmg, dex;
	private ArrayList<Effect> effects = new ArrayList<Effect>();
	private ArrayList<String> immunities = new ArrayList<String>();

	/**
	 * Creates a character
	 * @param name The name of the character
	 * @param desc The description of the character
	 * @param _a The HP the character starts with
	 * @param _b the DF the character starts with
	 * @param xp the XP the character starts with
	 * @param lv the LV the character starts with
	 */
	public Character(String name, String desc, int _a, int _b, int xp, int lv) {
		this.name = name;
		this.desc = desc;
		max_hp = _a;
		max_df = _b;
		hp = max_hp;
		df = max_df;
		this.xp = xp;
		this.lv = lv;
		set_dexterity(20);
	}

	/**
	 * get the character name
	 * @return name
	 */
	public String get_name() {
		return name;
	}

	/**
	 * get the description of the character
	 * @return description
	 */
	public String get_desc() {
		return desc;
	}

	/**
	 * This determines the maximum amount of health a character can have
	 * @return max_hp
	 */
	public int get_max_hp() {
		return max_hp;
	}

	/**
	 * This determines the maximum amount of defense a character can have
	 * @return max_df
	 */
	public int get_max_df() {
		return max_df;
	}

	/**
	 * This returns the amount of XP the character has.
	 * 
	 * For the player, they collect this from enemies.
	 * For enemies, they will drop this.
	 * @return xp
	 */
	public int get_xp() {
		return xp;
	}

	/**
	 * This returns the character's level. Level determines how strong the character is.
	 * @return lv
	 */
	public int get_lv() {
		return lv;
	}

	/**
	 * AKA Hit Points, represents the character's health.
	 * @return hp
	 */
	public int get_hp() {
		return hp;
	}

	/**
	 * AKA Defense, the amount of resistence a character has to attacks.
	 * @return df
	 */
	public int get_df() {
		return df;
	}

	/**
	 * AKA Damage. The amount of damage the character deals to enemies.
	 * @return dmg
	 */
	public int get_dmg() {
		return dmg;
	}

	/**
	 * AKA Dexterity. The chance out of 20 that a character's attack will hit.
	 * @return dex
	 */
	public int get_dex() {
		return dex;
	}

	/**
	 * Returns the amount of effects applied to character
	 * @return int
	 */
	public int get_effects_size() {
		return effects.size();
	}

	/**
	 * return effect object from index
	 * @param index index of effect
	 * @return Effect
	 */
	public Effect get_effect(int index) {
		return effects.get(index);
	}

	/**
	 * Returns a list of all effects applied to the character.
	 * @return String
	 */
	public String get_effects_list() {
		String str = "";
		for (int i = 0; i < get_effects_size(); i++) {
			str += get_effect(i).get_name();
			str += " (" + get_effect(i).get_turn_length() + ")";
			if (i != get_effects_size() - 1) {
				str += ", ";
			}
		}
		return str;
	}

	/**
	 * Set the damage using a formula (base )
	 * @param base Amount of damage when at level zero
	 */
	public void set_damage(int base) {
		dmg = (int) Math.round(base + (Math.pow(lv,1.15)));
	}

	/**
	 * Set dexterity directly. Dexterity is the chance out of 20 that an attack hits.
	 * @param dex max 20
	 */
	public void set_dexterity(int dex) {
		this.dex = dex;
	}

	/**
	 * Changes dexterity by the amount specified. Will not go below zero or above 20.
	 * @param amount to change it by
	 */
	public void change_dexterity(int amount) {
		int new_amount = get_dex() + amount;
		if (new_amount > 20) {
			set_dexterity(20);
		} else if (new_amount < 0) {
			set_dexterity(0);
		} else {
			set_dexterity(new_amount);
		}
	}

	/**
	 * Changes HP by this amount.
	 * @param amount to change hp by
	 */
	public void change_hp(int amount) {
		hp += amount;
	}

	/**
	 * Changes Defense by this amount.
	 * @param amount to change defense by
	 */
	public void change_df(int amount) {
		df += amount;
	}

	/***
	 * Applies damage effects 
	 * @param amount of damage being taken
	 */
	public void take_damage(int amount) {
		double a = amount * (1 - (df * 0.01));
		change_hp((int) Math.round(a) * (-1));
	}

	/**
	 * Adds the provided effect to the character's active effects.
	 * @param effect effect object
	 */
	public void add_effect(Effect effect) {
		boolean effect_exists = false;
		for (int i = 0; i < effects.size(); i++) {
			if (effects.get(i).get_name() == effect.get_name()) {
				effects.get(i).change_length(effect.get_turn_length());
				effect_exists = true;
			}
		}
		if (!effect_exists) {
			effects.add(effect);
		}
	}

	/**
	 * Removes the provided effect from the character's active effects.
	 * @param name The name of the Effect that needs to be removed
	 */
	public void remove_effect(String name) {
		for (int i = 0; i < effects.size(); i++) {
			if (effects.get(i).get_name() == name) {
				effects.remove(i);
			}
		}
	}

	/**
	 * Activates all effects at once. Returns strings for display.
	 * @return string
	 */
	public String run_effects() {
		String str = "";
		for (int i = 0; i < effects.size(); i++) {
			effects.get(i).activate_effect(this);
			str += effects.get(i).get_effect_info() + "\n";
		}
		for (int i = 0; i < effects.size(); i++) {
			effects.get(i).change_length(-1);
			if (effects.get(i).get_turn_length() <= 0) {
				effects.remove(i);
				i = 0;
			}
		}
		return str;
	}

	/**
	 * Adds an Effect (by name) to the immunities list
	 * @param effect Effect name
	 */
	public void add_immunity(String effect) {
		immunities.add(effect);
	}

	/**
	 * Return the amount of immunities in the immunity list
	 * @return int
	 */
	public int get_immunities_size() {
		return immunities.size();
	}

	/**
	 * Return the effect name at the index
	 * @param index of immunity list
	 * @return String
	 */
	public String get_immunity(int index) {
		return immunities.get(index);
	}

	/**
	 * Moves immunities to a copy
	 * @param copy enemy copy
	 */
	protected void copy_immunities_to(Enemy copy) {
		for (int i = 0; i < get_immunities_size(); i++) {
			copy.add_immunity(get_immunity(i));
		}
	}
}
