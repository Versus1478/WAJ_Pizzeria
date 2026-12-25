package sk.ukf.pizzeria.util;

public final class TextUtil {

	private static final int HOUR = 60;
	private static final int DAY = 24 * HOUR;

	private TextUtil() {
	}

	public static String count(long number, String one, String few, String many) {
		if (number == 1) {
			return number + " " + one;
		}
		return number + " " + (number >= 2 && number <= 4 ? few : many);
	}

	public static String pieces(int number) {
		return count(number, "kus", "kusy", "kusov");
	}

	public static String usage(long pizzaCount) {
		if (pizzaCount == 0) {
			return "nepoužíva sa";
		}
		return "v " + count(pizzaCount, "pizzi", "pizzách", "pizzách");
	}

	public static String waiting(long minutes) {
		if (minutes < 1) {
			return "teraz";
		}
		if (minutes < HOUR) {
			return minutes + " min";
		}
		if (minutes < DAY) {
			return minutes / HOUR + " h";
		}
		return minutes / DAY + " d";
	}

}
