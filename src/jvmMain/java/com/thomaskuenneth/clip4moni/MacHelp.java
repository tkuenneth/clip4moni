/*
 * Copyright 2013 - 2022 Thomas Kuenneth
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

import java.io.IOException;
import java.io.InputStream;
import java.util.logging.Level;
import java.util.logging.Logger;

/**
 * This is a Mac-specific helper class. It executes AppleScript scripts.
 *
 * @author Thomas Kuenneth
 */
public class MacHelp {

    private static final String TAG = MacHelp.class.getName();
    private static final Logger LOGGER = Logger.getLogger(TAG);

    /**
     * Activates an app.
     *
     * @param name app to activate
     */
    public static void activateApp(String name) {
        if (name != null) {
            String script = "tell application \"" + name + "\"\nactivate\nend tell";
            run(script);
        }
    }

    /**
     * Gets the name of the frontmost app.
     *
     * @return name of the frontmost app or {@code null}
     */
    public static String getFrontmostApp() {
        String script = "tell application \"System Events\"\nitem 1 of (get name of processes whose frontmost is true)\nend tell";
        return run(script);
    }

    private static String run(String script) {
        StringBuilder sbIS = new StringBuilder();
        StringBuilder sbES = new StringBuilder();
        ProcessBuilder pb = new ProcessBuilder("/usr/bin/osascript", "-e", script);
        int result = start(pb, sbIS, sbES);
        if (result == 0) {
            return sbIS.toString().trim();
        } else {
            LOGGER.log(Level.SEVERE, sbES.toString());
            return null;
        }
    }

    /**
     * Starts a process.
     *
     * @param pb   ProcessBuilder instance
     * @param sbIS StringBuilder to recieve the input stream
     * @param sbES StringBuilder to recieve the error stream
     * @return return value of the process
     */
    private static int start(ProcessBuilder pb, StringBuilder sbIS, StringBuilder sbES) {
        int exit = 1;
        try {
            Process p = pb.start();
            InputStream is = p.getInputStream();
            int isData;
            InputStream es = p.getErrorStream();
            int esData;
            while (true) {
                isData = is.read();
                esData = es.read();
                if (isData != -1) {
                    sbIS.append((char) isData);
                }
                if (esData != -1) {
                    sbES.append((char) esData);
                }
                if ((isData == -1) && (esData == -1)) {
                    try {
                        exit = p.exitValue();
                        break;
                    } catch (IllegalThreadStateException e) {
                        // no logging needed... just waiting
                    }
                }
            }
        } catch (IOException e) {
            LOGGER.log(Level.SEVERE, "exception while reading", e);
        }
        return exit;
    }
}
