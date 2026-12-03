package com.leonardo.miumiu_project_nmp.helper

class ValidasiHelper {
    companion object {
        fun isEmailValid(email: String): Boolean {
            val cleanEmail = email.trim()
            if (cleanEmail.isEmpty() || cleanEmail.contains(" ")) {
                return false
            }

            val atIndex = cleanEmail.indexOf("@")
            val lastAtIndex = cleanEmail.lastIndexOf("@")
            if (atIndex <= 0 || atIndex != lastAtIndex) {
                return false
            }

            val domain = cleanEmail.substring(atIndex + 1)
            val dotIndex = domain.indexOf(".")
            if (dotIndex <= 0 || dotIndex >= domain.length - 1 || domain.endsWith(".")) {
                return false
            }

            return true
        }

        fun isLinkGoogleMaps(url: String): Boolean {
            val cleanUrl = url.trim().lowercase()
            if (cleanUrl.isEmpty() || cleanUrl.contains(" ")) {
                return false
            }

            if (cleanUrl.startsWith("https://maps.app.goo.gl/") && cleanUrl.length > "https://maps.app.goo.gl/".length) {
                return true
            }
            if (cleanUrl.startsWith("http://maps.app.goo.gl/") && cleanUrl.length > "http://maps.app.goo.gl/".length) {
                return true
            }
            if (cleanUrl.startsWith("https://goo.gl/maps/") && cleanUrl.length > "https://goo.gl/maps/".length) {
                return true
            }
            if (cleanUrl.startsWith("https://maps.google.com/") && cleanUrl.length > "https://maps.google.com/".length) {
                return true
            }
            if (cleanUrl.startsWith("https://www.google.com/maps") && cleanUrl.length > "https://www.google.com/maps/".length) {
                return true
            }

            return false
        }
    }
}
