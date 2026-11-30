package com.hapifyme.api.utils;

import net.datafaker.Faker;

/**
 * Genereaza date unice pentru fiecare rulare, ca testele sa fie independente.
 */
public final class DataGenerator {

    private static final Faker FAKER = new Faker();

    private DataGenerator() {
    }

    /** Ex: test_user_1732750000000@gmail.com — unic la fiecare rulare. */
    public static String uniqueEmail() {
        return "test_user_" + System.currentTimeMillis() + "@gmail.com";
    }

    public static String firstName() {
        return sanitize(FAKER.name().firstName());
    }

    public static String lastName() {
        return sanitize(FAKER.name().lastName());
    }

    public static String password() {
        return ConfigManager.get("test.password");
    }

    /** Scoate apostrofuri/spatii (ex: O'Connor) ca sa nu deranjeze validarea API-ului. */
    private static String sanitize(String value) {
        return value.replaceAll("[^A-Za-z]", "");
    }
}
