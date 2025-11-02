package language;

import java.util.*;
import java.io.*;

public class LanguageManager {
    private ResourceBundle bundle;
    private final Locale locale;

    public LanguageManager(String languageCode) {
        this.locale = Locale.forLanguageTag(languageCode);
        try {
            File file = new File("resources/messages_" + languageCode + ".properties");
            FileInputStream fis = new FileInputStream(file);
            bundle = new PropertyResourceBundle(fis);
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    public String get(String key) {
        return bundle.getString(key);
    }

    public Locale getLocale() {
        return locale;
    }
}
