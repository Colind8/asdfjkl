package effects;
import characters.Character;

/**
 * 
 * Changes the player's dexterity by a certain amount for the duration of the effect.
 */
public class DexterEffect extends Effect {
	private int dexterity_amount;
	/**
	 * DexterEffect constructor
	 * @param name The name of the effect
	 * @param desc The effect's description
	 * @param turn_length How many turns the effect lasts
	 * @param dexterity_amount The amount of dex to change for the effects duration
	 */
	public DexterEffect(String name, String desc, int turn_length, int dexterity_amount) {
		super(name,desc,turn_length);
		this.dexterity_amount = dexterity_amount;
	}

	
	@Override
	public void activate_effect(Character character) {
		character.change_dexterity(dexterity_amount);
	}

	
	@Override
	public String get_effect_info() {
		return get_desc() + " for " + dexterity_amount + "dex";
	}

	@Override
	public DexterEffect copy() {
		return new DexterEffect(get_name(), get_desc(), get_turn_length(), dexterity_amount);
	}
}
