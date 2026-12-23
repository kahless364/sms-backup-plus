package com.zegoggles.smssync.mail.ssl;

import com.fsck.k9.mail.ssl.DefaultTrustedSocketFactory;
import com.fsck.k9.mail.ssl.TrustedSocketFactory;

import java.io.IOException;
import java.lang.reflect.Method;
import java.net.Socket;
import java.security.Provider;
import java.security.SecureRandom;
import java.security.Security;
import java.util.Arrays;
import java.util.List;

import javax.net.ssl.HandshakeCompletedListener;
import javax.net.ssl.KeyManager;
import javax.net.ssl.SSLContext;
import javax.net.ssl.SSLContextSpi;
import javax.net.ssl.SSLEngine;
import javax.net.ssl.SSLServerSocketFactory;
import javax.net.ssl.SSLSession;
import javax.net.ssl.SSLSessionContext;
import javax.net.ssl.SSLSocket;
import javax.net.ssl.SSLSocketFactory;
import javax.net.ssl.TrustManager;

import static com.google.common.truth.Truth.assertWithMessage;

/**
 * TEST-ONLY TLS provider whose sockets support TLS 1.0 and 1.1 and have them switched on by default (story U-071,
 * Amendment A8). It is not production code and must not be used outside tests.
 *
 * <p><b>Why it exists.</b> A test that says "the factory turns the old versions off" needs a socket on which they
 * are on. Until Robolectric 4.15.1 the default test provider (Conscrypt 2.5.2) gave one; Conscrypt 2.8.0, which
 * Robolectric 4.18.1 brings, supports only TLS 1.2 and 1.3. This provider gives the same starting point under any
 * version: while it is installed, {@code SSLContext.getInstance("TLS")} returns sockets that support and enable
 * {@link #PROTOCOLS}, with the cipher suites the real provider enables by default.
 *
 * <p><b>What it shows and does not show.</b> The sockets only hold the lists that are set on them, so a check says
 * what a factory's whole {@code createSocket} leaves enabled, in either call shape. They cannot connect or
 * handshake, and nothing is shown about a real provider or a device.
 *
 * <p><b>Global state.</b> The provider is installed first in the JVM's list only inside
 * {@link #assertTurnsOldVersionsOff} and removed in its finally block. The default factory's static lists are
 * computed at its class initialisation, so the check initialises that class before it installs the provider.
 *
 * <p><b>Its name</b> contains "Test" on purpose: the coverage report reads the test classes too and leaves out only
 * names with "Test" in them ({@code jacocoFileFilter} in {@code app/build.gradle}).
 */
public final class OldVersionTestTlsProvider extends Provider {
    private static final long serialVersionUID = 1L;
    private static final String NAME = "U071OldVersionTls";

    /** Supported and enabled by default, as Conscrypt 2.5.2 has them. */
    private static final String[] PROTOCOLS = {"TLSv1", "TLSv1.1", "TLSv1.2", "TLSv1.3"};

    private OldVersionTestTlsProvider(final String[] suites) {
        super(NAME, 1.0, "test only");
        putService(new Service(this, "SSLContext", "TLS", Context.class.getName(), null, null) {
            @Override
            public Object newInstance(Object parameter) {
                return new Context(suites);
            }
        });
    }

    /**
     * Creates a socket through {@code factory} while the provider is installed, in the direct shape or layered
     * over a plain socket, and asserts that exactly TLS 1.2 and TLS 1.3 are enabled on it. The precondition, that
     * the provider's own default socket enables every version of {@link #PROTOCOLS}, is checked on the spot, so
     * the absence of the old ones can only be the factory's doing. The list the default factory works out for
     * such a socket is checked too, because its static list comes from the provider present when its class was
     * initialised, which may not know the old versions at all. That last check must not be dropped as redundant:
     * under Conscrypt 2.8.0 the static list holds no old version even with the TLS 1.2 floor removed, so it is the
     * only check here that notices a removed floor.
     */
    public static void assertTurnsOldVersionsOff(String label, TrustedSocketFactory factory, String host, boolean layered)
            throws Exception {
        Method listStep = DefaultTrustedSocketFactory.class.getDeclaredMethod("protocolsToEnable", SSLSocket.class);
        listStep.setAccessible(true);
        Class.forName(DefaultTrustedSocketFactory.class.getName());
        String[] suites;
        try (SSLSocket real = defaultSocket()) {
            suites = real.getEnabledCipherSuites();
        }

        Provider provider = new OldVersionTestTlsProvider(suites);
        Security.insertProviderAt(provider, 1);
        try (SSLSocket untouched = defaultSocket();
             Socket plain = layered ? new Socket() : null;
             SSLSocket created = (SSLSocket) factory.createSocket(plain, host, 993, null)) {
            assertWithMessage(label + ": precondition: a default socket of the test provider enables the old versions")
                    .that(Arrays.asList(untouched.getEnabledProtocols())).containsExactlyElementsIn(PROTOCOLS);
            assertWithMessage(label + ": precondition: the factory's socket comes from the test provider")
                    .that(created).isInstanceOf(ListSocket.class);
            assertWithMessage(label + ": enabled protocols where the provider enables TLS 1.0 and 1.1 by default")
                    .that(Arrays.asList(created.getEnabledProtocols())).containsExactly("TLSv1.2", "TLSv1.3");
            List<String> computed = Arrays.asList((String[]) listStep.invoke(null, untouched));
            assertWithMessage(label + ": the list the default factory works out for such a provider")
                    .that(computed).containsExactly("TLSv1.2", "TLSv1.3").inOrder();
        } finally {
            Security.removeProvider(NAME);
        }
    }

    private static SSLSocket defaultSocket() throws Exception {
        SSLContext context = SSLContext.getInstance("TLS");
        context.init(null, null, null);
        return (SSLSocket) context.getSocketFactory().createSocket();
    }

    private static final class Context extends SSLContextSpi {
        private final String[] suites;

        Context(String[] suites) {
            this.suites = suites;
        }

        @Override
        protected void engineInit(KeyManager[] keys, TrustManager[] trust, SecureRandom random) {
            // no handshake is ever made, so nothing is kept
        }

        @Override
        protected SSLSocketFactory engineGetSocketFactory() {
            return new ListSocketFactory(suites);
        }

        @Override
        protected SSLServerSocketFactory engineGetServerSocketFactory() {
            throw new UnsupportedOperationException();
        }

        @Override
        protected SSLEngine engineCreateSSLEngine() {
            throw new UnsupportedOperationException();
        }

        @Override
        protected SSLEngine engineCreateSSLEngine(String host, int port) {
            throw new UnsupportedOperationException();
        }

        @Override
        protected SSLSessionContext engineGetServerSessionContext() {
            throw new UnsupportedOperationException();
        }

        @Override
        protected SSLSessionContext engineGetClientSessionContext() {
            throw new UnsupportedOperationException();
        }
    }

    private static final class ListSocketFactory extends SSLSocketFactory {
        private final String[] suites;

        ListSocketFactory(String[] suites) {
            this.suites = suites;
        }

        @Override
        public Socket createSocket() {
            return new ListSocket(suites);
        }

        @Override
        public Socket createSocket(Socket socket, String host, int port, boolean autoClose) {
            return new ListSocket(suites);
        }

        @Override
        public String[] getDefaultCipherSuites() {
            return suites.clone();
        }

        @Override
        public String[] getSupportedCipherSuites() {
            return suites.clone();
        }

        @Override
        public Socket createSocket(String host, int port) {
            throw new UnsupportedOperationException();
        }

        @Override
        public Socket createSocket(String host, int port, java.net.InetAddress local, int localPort) {
            throw new UnsupportedOperationException();
        }

        @Override
        public Socket createSocket(java.net.InetAddress host, int port) {
            throw new UnsupportedOperationException();
        }

        @Override
        public Socket createSocket(java.net.InetAddress host, int port, java.net.InetAddress local, int localPort) {
            throw new UnsupportedOperationException();
        }
    }

    /** Holds the enabled lists; never connected. */
    private static final class ListSocket extends SSLSocket {
        private final String[] supportedSuites;
        private String[] suites;
        private String[] protocols = PROTOCOLS.clone();

        ListSocket(String[] suites) {
            this.supportedSuites = suites.clone();
            this.suites = suites.clone();
        }

        @Override
        public String[] getSupportedCipherSuites() {
            return supportedSuites.clone();
        }

        @Override
        public String[] getEnabledCipherSuites() {
            return suites.clone();
        }

        @Override
        public void setEnabledCipherSuites(String[] enabled) {
            suites = enabled.clone();
        }

        @Override
        public String[] getSupportedProtocols() {
            return PROTOCOLS.clone();
        }

        @Override
        public String[] getEnabledProtocols() {
            return protocols.clone();
        }

        @Override
        public void setEnabledProtocols(String[] enabled) {
            protocols = enabled.clone();
        }

        @Override
        public void startHandshake() throws IOException {
            throw new IOException("test-only socket: no handshake");
        }

        @Override
        public SSLSession getSession() {
            throw new UnsupportedOperationException();
        }

        @Override
        public void addHandshakeCompletedListener(HandshakeCompletedListener listener) {
        }

        @Override
        public void removeHandshakeCompletedListener(HandshakeCompletedListener listener) {
        }

        @Override
        public void setUseClientMode(boolean mode) {
        }

        @Override
        public boolean getUseClientMode() {
            return true;
        }

        @Override
        public void setNeedClientAuth(boolean need) {
        }

        @Override
        public boolean getNeedClientAuth() {
            return false;
        }

        @Override
        public void setWantClientAuth(boolean want) {
        }

        @Override
        public boolean getWantClientAuth() {
            return false;
        }

        @Override
        public void setEnableSessionCreation(boolean flag) {
        }

        @Override
        public boolean getEnableSessionCreation() {
            return true;
        }
    }
}
