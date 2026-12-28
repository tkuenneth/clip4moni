/*
 * Copyright 2015 - 2022 Thomas Kuenneth
 *
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 *
 *     http://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 */
package com.thomaskuenneth.clip4moni;

import java.util.logging.Level;
import java.util.logging.Logger;

/**
 * This class contains static string utility methods.
 *
 * @author thomas
 */
public final class StringUtils {

    private static final String CLASSNAME = StringUtils.class.getName();
    private static final Logger LOGGER = Logger.getLogger(CLASSNAME);
    public static final String EMPTY = "";

    public static String decode(String s) {
        StringBuilder sb = new StringBuilder();
        int length = s.length();
        int i = 0;
        while (i < length) {
            char ch = s.charAt(i);
            i += 1;
            if (ch == '\\') {
                if ((i) == length) {
                    sb.append(ch);
                    continue;
                }
                ch = s.charAt(i);
                i += 1;
                switch (ch) {
                    case 'u', 'U' -> {
                        int end = i + 4;
                        if (end > length) {
                            sb.append(ch);
                        } else {
                            String val = s.substring(i, end);
                            try {
                                ch = (char) Long.parseLong(val, 16);
                                sb.append(ch);
                                i = end;
                            } catch (NumberFormatException e) {
                                LOGGER.log(Level.SEVERE, "decode()", e);
                            }
                        }
                    }
                    case '\\' -> sb.append(ch);
                }
            } else {
                sb.append(ch);
            }
        }
        return sb.toString();
    }

    private StringUtils() {
    }
}
