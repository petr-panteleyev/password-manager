// Copyright © Petr Panteleyev
// SPDX-License-Identifier: MIT
open module password.manager {
    requires java.xml;
    requires java.logging;
    requires java.desktop;

    requires javafx.base;
    requires javafx.controls;
    requires javafx.graphics;

    requires org.apache.commons.codec;
    requires org.panteleyev.crypto;
    requires org.panteleyev.xml;
    requires org.panteleyev.fx;
    requires org.panteleyev.freedesktop;
    requires org.panteleyev.util;

    requires org.controlsfx.controls;
}
