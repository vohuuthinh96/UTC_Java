package com.minisupermarket.util;

import com.minisupermarket.model.Account;

/**
 * Quan ly phien dang nhap hien tai cua nguoi dung.
 */
public class SessionManager {

    private static Account currentAccount;

    public static Account getCurrentAccount() {
        return currentAccount;
    }

    public static void setCurrentAccount(Account account) {
        currentAccount = account;
    }

    public static boolean isLoggedIn() {
        return currentAccount != null;
    }

    public static boolean isAdmin() {
        return currentAccount != null && currentAccount.isAdmin();
    }

    public static void clear() {
        currentAccount = null;
    }
}
