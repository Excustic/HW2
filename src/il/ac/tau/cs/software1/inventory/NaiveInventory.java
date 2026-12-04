package il.ac.tau.cs.software1.inventory;

/*
 * A simple array-based Inventory (Question 6).
 */
public class NaiveInventory implements Inventory {

	private static final int INITIAL_CAPACITY = 100;
	private Collectible[] items;
	private int storedItems;

	public NaiveInventory() {
		items = new Collectible[INITIAL_CAPACITY];
		storedItems = 0;
	}

	@Override
	public void collect(Collectible collectible) {
		// Expand array if full
		if (storedItems == items.length) {
			Collectible[] temp = new Collectible[items.length * 2];
			for (int i = 0; i < items.length; i++) {
				temp[i] = items[i];
			}
			items = temp;
		}
		items[storedItems++] = collectible;
	}

	@Override
	public float getTotalWeight() {
		float total = 0;
		for (int i = 0; i < storedItems; i++) {
			if (items[i] == null)
				continue;
			total += items[i].getWeight();
		}
		return total;
	}

	@Override
	public int getCurrentCount() {
		return storedItems;
	}

	// Returns the array of Collectibles that is stored in the field of this class
	public Collectible[] getCollArr() {
		return items;
	}
}
