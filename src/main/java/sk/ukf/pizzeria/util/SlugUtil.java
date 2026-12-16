package sk.ukf.pizzeria.util;

import java.text.Normalizer;
import java.util.Locale;

public final class SlugUtil {

	private SlugUtil() {
	}

	public static String slugify(String text) {
		return slugify(text, "pizza");
	}

	public static String slugify(String text, String fallback) {
		String withoutAccents = Normalizer.normalize(text, Normalizer.Form.NFD).replaceAll("\\p{M}", "");
		String slug = withoutAccents.toLowerCase(Locale.ROOT)
				.replaceAll("[^a-z0-9]+", "-")
				.replaceAll("^-+|-+$", "");
		return slug.isEmpty() ? fallback : slug;
	}

}
