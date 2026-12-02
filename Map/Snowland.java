package Map;

import effects.DexterEffect;
import items.Item;

public class Snowland extends Location {
	public Snowland() {
		super("Snowland", "It's cold and there's snow everywhere. There is nothing but snow in this area apart from a few living snowmen.\n\nDown South is Greenly.");
		add_enemy(new characters.Snowman("Snowman", "It's wearing a magic hat.", 10, 1, 5, 1));
		add_item(new Item("Snowball","It's cold",1,-1,new DexterEffect("Chilly", "chilled", 2, -3)));
	}
}
