/*
 * Copyright 2013 - 2018 Thomas Kuenneth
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

import java.io.*;
import java.nio.charset.StandardCharsets;
import java.util.Arrays;
import java.util.logging.Level;
import java.util.logging.Logger;

/**
 * This class provides static helper methods to read and write files.
 *
 * @author Thomas Kuenneth
 */
public class FileHelper {

    private static final String TAG = FileHelper.class.getName();
    private static final Logger LOGGER = Logger.getLogger(TAG);
    private static final byte[] MAGIC = {0x2, 0x9, 0x0, 0x8};

    /**
     * Saves a string to a file using UTF-8. The first four bytes form a magic
     * number: 0x2, 0x9, 0x0, 0x8
     *
     * @param f    the file
     * @param text the string
     * @return true if the file could be written successfully, false otherwise
     */
    public static boolean saveFile(File f, String text) {
        boolean result = false;
        FileOutputStream fos = null;
        try {
            fos = new FileOutputStream(f);
            byte[] buf = text.getBytes(StandardCharsets.UTF_8);
            fos.write(MAGIC);
            fos.write(buf);
            result = true;
        } catch (IOException e) {
            LOGGER.throwing(TAG, "saveFile", e);
        } finally {
            if (fos != null) {
                try {
                    fos.close();
                } catch (IOException e) {
                    LOGGER.throwing(TAG, "saveFile", e);
                }
            }
        }
        return result;
    }

    /**
     * Reads a file. It is assumed that the content is encoded using UTF-8 if
     * the first four bytes are equal to 0x2, 0x9, 0x0, 0x8.
     *
     * @param f the file
     * @return the contents of the file as a string
     */
    public static String loadFile(File f) {
        String result = null;
        if (f != null) {
            int len = (int) f.length();
            byte[] buf = new byte[len];
            FileInputStream fin = null;
            try {
                fin = new FileInputStream(f);
                var read = fin.read(buf);
                if (len != read)
                    LOGGER.log(Level.SEVERE, String.format("length is %d but %d bytes were read", len, read));
            } catch (IOException e) {
                LOGGER.throwing(TAG, "loadFile", e);
            } finally {
                if (fin != null) {
                    try {
                        fin.close();
                    } catch (IOException e) {
                        LOGGER.throwing(TAG, "loadFile", e);
                    }
                }
            }
            if (len >= 4) {
                if (Arrays.equals(MAGIC, Arrays.copyOfRange(buf, 0, 4))) {
                    return new String(buf, 4, len - 4, StandardCharsets.UTF_8);
                }
            }
            result = new String(buf);
        }
        return result;
    }

    /**
     * Checks if a file starts with a magic.
     *
     * @param f file to check
     * @return true if the file starts with a magic
     */
    public static boolean hasMagic(File f) {
        boolean result = false;
        if (f != null) {
            byte[] buf = new byte[4];
            FileInputStream fin = null;
            try {
                fin = new FileInputStream(f);
                if (fin.read(buf) == 4) {
                    result = Arrays.equals(MAGIC, Arrays.copyOfRange(buf, 0, 4));
                }
            } catch (IOException e) {
                LOGGER.throwing(TAG, "hasMagic()", e);
            } finally {
                if (fin != null) {
                    try {
                        fin.close();
                    } catch (IOException e) {
                        LOGGER.throwing(TAG, "hasMagic()", e);
                    }
                }
            }
        }
        return result;
    }
}
