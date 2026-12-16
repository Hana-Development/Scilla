package org.hanayori.scilla.utils;

import lombok.experimental.UtilityClass;

@UtilityClass
public class StringUtils {

    public String rb(String string) {
        return string.replace(" ", "");
    }
}
