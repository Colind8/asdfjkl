package Map;

import items.Item;

public class Greenly extends Location {
	public Greenly() {
		super("Greenly", "A green field with a few trees. There are lots of daisies around and a rose bush nearby. The danger seems very minimal with just basic slimes and leaf monsters.\n\nUp North is Snowland.\nJust East is the city of JamesTown.");
		add_enemy(new characters.Slime("Slime", "A small green slime.", 10, 1, 5, 1));
		add_enemy(new characters.IvyMonster("IvyMonster", "A creature made of leaves?", 10, 1, 5, 1));
		add_item(new Item("Daisies", "It has a healing aura to it", 1, -1, new effects.HealingEffect("Healing", "healed", 2, 2)));
		add_item(new Item("Roses", "Offer a lovely helping of thorns.", 1,0, 1));
	}
}
