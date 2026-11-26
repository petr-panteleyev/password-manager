// Copyright (c) Petr Panteleyev
// SPDX-License-Identifier: MIT
package org.panteleyev.pwdmanager.otp;

/// TOTP generator result.
///
/// @param code    generated code
/// @param seconds code seconds
public record TotpResult(String code, int seconds) {
}
