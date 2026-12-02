package Map;

import items.Item;

public class JamesTown extends Location {
	public JamesTown() {
		super("Jamestown", "A really cruddy town filled with bandits and sadness. Something tells you the loot is not that great.");
		add_item(new Item("Coin", "It looks diseased", 1, -1, new effects.HealingEffect("Diseased", "diseased", 10, -1)));
	}
}
