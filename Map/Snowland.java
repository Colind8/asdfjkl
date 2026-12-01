package Map;
import items.Item;
public class Snowland extends Location {
	public Snowland() {
		super("Snowland", "A cold, snowy land with a few trees.");
		add_connection(new Greenly());
		add_enemy(new characters.Snowman("Snowman", "It's wearing a magic hat.", 10, 1, 5, 1));
	}
}
