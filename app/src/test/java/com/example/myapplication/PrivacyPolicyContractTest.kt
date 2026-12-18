package com.example.myapplication

import java.io.File
import org.junit.Assert.assertTrue
import org.junit.Test

class PrivacyPolicyContractTest {
    private val repositoryRoot = generateSequence(File(requireNotNull(System.getProperty("user.dir")))) { it.parentFile }
        .first { File(it, "settings.gradle.kts").isFile }

    @Test
    fun publishedSourcesContainTheCurrentConsentVersionAndRequiredDisclosures() {
        val version = PrivacyConsent.POLICY_VERSION
        val policies = listOf(
            "docs/privacy-policy-en.txt",
            "docs/privacy-policy-ru.txt",
            "docs/privacy-policy-es.txt",
            "docs/privacy-policy.html",
            "app/src/main/res/values/privacy.xml",
            "app/src/main/res/values-ru/privacy.xml",
            "app/src/main/res/values-es/privacy.xml"
        ).map { File(repositoryRoot, it) }

        policies.forEach { file ->
            assertTrue("Missing policy source: $file", file.isFile)
            val text = file.readText()
            assertTrue("$file must mention policy version $version", text.contains("$version"))
            assertTrue("$file must name AdMob", text.contains("AdMob"))
            assertTrue("$file must name UMP", text.contains("UMP"))
            assertTrue("$file must contain the privacy contact", text.contains("alex.fitlin@gmail.com"))
            assertTrue("$file must link Google's privacy policy", text.contains("https://policies.google.com/privacy"))
        }
    }
}

