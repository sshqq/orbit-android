package org.telegram.owpengram;

import org.telegram.ui.CountrySelectActivity;

import java.util.List;

/** The +384 code of Orbit numbers. The same line is in assets/countries.txt. */
public class OrbitCountry {

    public static final String CODE = "384";
    public static final String ISO2 = "XO";
    public static final String NAME = "Orbit";
    public static final String PATTERN = "XXX XXX XXX";
    public static final String EMOJI = "\uD83E\uDE90";

    private static final String ANONYMOUS_NUMBERS_CODE = "888";

    public static CountrySelectActivity.Country create() {
        final CountrySelectActivity.Country country = new CountrySelectActivity.Country();
        country.name = NAME;
        country.defaultName = NAME;
        country.code = CODE;
        country.shortname = ISO2;
        return country;
    }

    public static CountrySelectActivity.Country find(List<CountrySelectActivity.Country> countries) {
        for (CountrySelectActivity.Country country : countries) {
            if (CODE.equals(country.code)) {
                return country;
            }
        }
        return null;
    }

    /** Codes from the server list that are dropped: +384 is always ours, +888 is not used in Orbit. */
    public static boolean isReplacedCode(String code) {
        return CODE.equals(code) || ANONYMOUS_NUMBERS_CODE.equals(code);
    }

    /** "+384 XXX XXX XXX" for an Orbit number, also while it is incomplete; null for other numbers. */
    public static String format(String phone) {
        if (phone == null) {
            return null;
        }
        final StringBuilder digits = new StringBuilder();
        for (int i = 0; i < phone.length(); i++) {
            final char c = phone.charAt(i);
            if (c >= '0' && c <= '9') {
                digits.append(c);
            }
        }
        if (!phone.trim().startsWith("+") || digits.indexOf(CODE) != 0) {
            return null;
        }
        final StringBuilder result = new StringBuilder("+");
        for (int i = 0; i < digits.length(); i++) {
            if (i > 0 && i % 3 == 0 && i <= 9) {
                result.append(' ');
            }
            result.append(digits.charAt(i));
        }
        return result.toString();
    }
}
