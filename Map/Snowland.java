package Map;

import effects.HealingEffect;
import items.Item;

public class Snowland extends Location {
	public Snowland() {
		super("Snowland", "A cold, snowy land with a few trees.");
		add_enemy(new characters.Snowman("Snowman", "It's wearing a magic hat.", 10, 1, 5, 1));
		add_item(new Item("Snowberries", "A bright berry warmed by a little magic.", 2, -1,
				new HealingEffect("Snowberry", "healed", 2, 3)));
		add_item(new Item("Ice Crystal", "A sharp crystal with a chilly bite.", 2, 0, 3));
	}
}
