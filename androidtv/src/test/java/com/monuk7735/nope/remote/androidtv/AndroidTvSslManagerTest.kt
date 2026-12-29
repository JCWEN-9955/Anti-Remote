package com.monuk7735.nope.remote.androidtv

import com.monuk7735.nope.remote.androidtv.ssl.AndroidTvSslManager
import java.io.File
import java.io.FileOutputStream
import java.math.BigInteger
import java.security.KeyPairGenerator
import java.security.KeyStore
import java.security.cert.Certificate
import java.security.interfaces.RSAPublicKey
import java.util.Date
import org.bouncycastle.asn1.x500.X500Name
import org.bouncycastle.cert.jcajce.JcaX509CertificateConverter
import org.bouncycastle.cert.jcajce.JcaX509v3CertificateBuilder
import org.bouncycastle.operator.jcajce.JcaContentSignerBuilder
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.rules.TemporaryFolder

class AndroidTvSslManagerTest {

    @Rule
    @JvmField
    val tempFolder = TemporaryFolder()

    private val hex64Regex = Regex("^[0-9a-f]{64}$")

    @Test
    fun testGeneratesUniqueHighEntropyPasswordPerInstall() {
        val dir1 = tempFolder.newFolder("install1")
        val dir2 = tempFolder.newFolder("install2")

        AndroidTvSslManager(dir1)
        AndroidTvSslManager(dir2)

        val ks1 = File(dir1, "androidtv_keystore.p12")
        val ks2 = File(dir2, "androidtv_keystore.p12")
        val passFile1 = File(dir1, "androidtv_keystore.pass")
        val passFile2 = File(dir2, "androidtv_keystore.pass")

        assertTrue(ks1.exists())
        assertTrue(ks2.exists())
        assertTrue(passFile1.exists())
        assertTrue(passFile2.exists())

        val pass1 = passFile1.readText(Charsets.UTF_8).trim()
        val pass2 = passFile2.readText(Charsets.UTF_8).trim()

        assertTrue("Expected 64-char lowercase hex password", hex64Regex.matches(pass1))
        assertTrue("Expected 64-char lowercase hex password", hex64Regex.matches(pass2))
        assertNotEquals(pass1, pass2)
    }

    @Test
    fun testPersistsIdentityAndCreatesSslContextAcrossReload() {
        val dir = tempFolder.newFolder("persist")

        val first = AndroidTvSslManager(dir)
        val firstCert = first.getClientCertificate()
        val firstPub = first.getClientPublicKey()

        val second = AndroidTvSslManager(dir)
        val secondCert = second.getClientCertificate()
        val secondPub = second.getClientPublicKey()

        assertEquals(firstCert.serialNumber, secondCert.serialNumber)
        assertEquals(firstPub.modulus, secondPub.modulus)
        assertEquals(firstPub.publicExponent, secondPub.publicExponent)
        assertTrue(second.getKeyManagers().isNotEmpty())
        assertNotNull(second.createSslContext())
    }

    @Test
    fun testLegacyKeystoreWithoutPasswordFileRegeneratesCleanly() {
        val dir = tempFolder.newFolder("legacy")
        val legacyKeystoreFile = File(dir, "androidtv_keystore.p12")
        val passwordFile = File(dir, "androidtv_keystore.pass")

        val keyGen = KeyPairGenerator.getInstance("RSA")
        keyGen.initialize(2048)
        val keyPair = keyGen.generateKeyPair()
        val now = System.currentTimeMillis()
        val subject = X500Name("CN=LegacyFixture")
        val certBuilder = JcaX509v3CertificateBuilder(
            subject,
            BigInteger.valueOf(123456L),
            Date(now - 60_000L),
            Date(now + 3_600_000L),
            subject,
            keyPair.public,
        )
        val signer = JcaContentSignerBuilder("SHA256withRSA").build(keyPair.private)
        val legacyCert = JcaX509CertificateConverter().getCertificate(certBuilder.build(signer))

        val dummyPassword = "legacy-test-fixture-pass".toCharArray()
        val ks = KeyStore.getInstance("PKCS12")
        ks.load(null, dummyPassword)
        ks.setKeyEntry(
            "atv_client_identity",
            keyPair.private,
            dummyPassword,
            arrayOf<Certificate>(legacyCert),
        )
        FileOutputStream(legacyKeystoreFile).use { fos ->
            ks.store(fos, dummyPassword)
        }
        assertFalse(passwordFile.exists())

        val manager = AndroidTvSslManager(dir)
        val newCert = manager.getClientCertificate()
        val legacyPub = keyPair.public as RSAPublicKey
        val newPub = manager.getClientPublicKey()

        assertTrue(passwordFile.exists())
        val generatedPass = passwordFile.readText(Charsets.UTF_8).trim()
        assertTrue(hex64Regex.matches(generatedPass))
        assertNotEquals(legacyCert.serialNumber, newCert.serialNumber)
        assertNotEquals(legacyPub.modulus, newPub.modulus)
        assertNotNull(manager.createSslContext())
    }

    @Test
    fun testClearPairingRemovesBothFilesAndAllowsRegeneration() {
        val dir = tempFolder.newFolder("clear")
        val keystoreFile = File(dir, "androidtv_keystore.p12")
        val passwordFile = File(dir, "androidtv_keystore.pass")

        val manager = AndroidTvSslManager(dir)
        val originalPass = passwordFile.readText(Charsets.UTF_8).trim()
        val originalModulus = manager.getClientPublicKey().modulus

        assertTrue(manager.clearPairing())
        assertFalse(keystoreFile.exists())
        assertFalse(passwordFile.exists())

        val regeneratedCert = manager.getClientCertificate()
        val regeneratedPass = passwordFile.readText(Charsets.UTF_8).trim()

        assertNotNull(regeneratedCert)
        assertTrue(keystoreFile.exists())
        assertTrue(passwordFile.exists())
        assertTrue(hex64Regex.matches(regeneratedPass))
        assertNotEquals(originalPass, regeneratedPass)
        assertNotEquals(originalModulus, manager.getClientPublicKey().modulus)
        assertNotNull(manager.createSslContext())
    }
}
