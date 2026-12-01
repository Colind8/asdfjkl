package Map;
import items.Item;
public class Greenly extends Location {
	public Greenly() {
		super("Greenly", "A green field with a few trees.");
		add_enemy(new characters.Slime("Slime", "A small green slime.", 10, 1, 5, 1));
		add_enemy(new characters.Goblin("Goblin", "A small green goblin.", 15, 2, 10, 1));
		add_item(new Item("Daisies", "It has a healing aura to it", 3, -1, new effects.HealingEffect("Healing", "healed", 2, 3)));
		add_item(new Item("Roses", "Offer a lovely helping of thorns.", 10,0, 3));
		add_connection(new Snowland());
	}
}
