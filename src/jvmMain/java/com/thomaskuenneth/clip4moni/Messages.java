/*
 * Copyright 2008 - 2018 Thomas Kuenneth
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

import java.util.ResourceBundle;

/**
 * @author Thomas Kuenneth
 */
public class Messages {

    private static final ResourceBundle B = ResourceBundle
            .getBundle("com.thomaskuenneth.clip4moni.Messages");

    // menu items
    public static final String MI_QUIT = getString("MI_QUIT");
    public static final String MI_INFO = getString("MI_INFO");
    public static final String MI_EDITLIST = getString("MI_EDITLIST");
    public static final String MI_GETFROMCLIPBOARD = getString("MI_GETFROMCLIPBOARD");
    public static final String MI_CLIPBOARD = getString("MI_CLIPBOARD");
    public static final String MI_SETTINGS = getString("MI_SETTINGS");
    public static final String MI_LAUNCH = getString("MI_LAUNCH");

    public static String getString(String key) {
        return B.getString(key);
    }
}
