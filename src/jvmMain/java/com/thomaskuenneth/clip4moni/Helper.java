/*
 * Helper.java
 *
 * This file is part of Clip4Moni.
 *
 * Copyright (C) 2008 - 2022  Thomas Kuenneth
 *
 * Clip4Moni is free software; you can redistribute it and/or
 * modify it under the terms of the GNU General Public License version 2
 * as published by the Free Software Foundation.
 *
 * This program is distributed in the hope that it will be useful,
 * but WITHOUT ANY WARRANTY; without even the implied warranty of
 * MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE.  See the
 * GNU General Public License for more details.
 *
 * You should have received a copy of the GNU General Public License
 * along with this program; if not, write to the Free Software
 * Foundation, Inc., 51 Franklin Street, Fifth Floor, Boston, MA  02110-1301, USA.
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
