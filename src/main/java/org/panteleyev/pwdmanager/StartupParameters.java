// Copyright (c) Petr Panteleyev
// SPDX-License-Identifier: MIT
package org.panteleyev.pwdmanager;

import java.io.File;

public record StartupParameters(File initialFile, String password, boolean saveFileName) {
}
