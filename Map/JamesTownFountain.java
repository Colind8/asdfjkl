package Map;

import items.Item;

public class JamesTownFountain extends Location {
	public JamesTownFountain() {
		super("Jamestown Fountain", "A really old wishing fountain with nothing of note about it... Except there's a shimmer coming from the water? Could it be? Something actually interesting in Jamestown???");
		add_item(new Item("Coin", "It looks diseased", 1, -1, new effects.HealingEffect("Diseased", "diseased", 10, -1)));
		add_enemy(new characters.Fairy("JamesTown Fairy", "An extremely weak fairy. It has no fight left in it.", 2, 0,99,1));
	}
}
