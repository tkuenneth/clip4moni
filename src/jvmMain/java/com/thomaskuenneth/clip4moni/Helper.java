/*
 * Copyright 2008 - 2022 Thomas Kuenneth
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

import java.io.File;

public class Helper {

    private static final String OS_NAME = System.getProperty("os.name");
    private static final String HOME_DIR = System.getProperty("user.home");

    public static final String LISTNAME = "Clip4Moni.list";
    public static final String PROGNAME = Messages.getString("PROGNAME");

    public static boolean isMacOSX() {
        return OS_NAME.toLowerCase().startsWith("mac os x");
    }

    public static String getLibraryDir() {
        String path;
        if (isMacOSX()) {
            path = HOME_DIR + File.separator + "Library" + File.separator
                    + "Preferences";
        } else {
            path = HOME_DIR;
        }
        return path;
    }
}
