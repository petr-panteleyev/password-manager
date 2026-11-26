// Copyright (c) Petr Panteleyev
// SPDX-License-Identifier: MIT
package org.panteleyev;

import java.util.UUID;

public final class TestUtil {
    public static String randomString() {
        return UUID.randomUUID().toString();
    }

    private TestUtil() {
    }
}
