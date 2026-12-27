import java.lang.reflect.*; import java.net.*; import java.security.*; import java.security.cert.*; import java.util.*; import javax.net.ssl.*;
/** Read-only: which protocols do the app's own sockets enable on this device? No account, no message, no server but a loopback listener. */
public class TlsFloorProbe {
    static void show(String n, Object s) { SSLSocket k=(SSLSocket)s; System.out.println(n+" enabled="+Arrays.toString(k.getEnabledProtocols())+" supported="+Arrays.toString(k.getSupportedProtocols())+" class="+k.getClass().getName()); }
    public static void main(String[] a) throws Exception {
        System.out.println("sdk="+Class.forName("android.os.Build$VERSION").getField("SDK_INT").get(null)+" release="+Class.forName("android.os.Build$VERSION").getField("RELEASE").get(null)+" provider="+SSLContext.getInstance("TLS").getProvider());
        ServerSocket ss=new ServerSocket(0,8,InetAddress.getByName("127.0.0.1")); int port=ss.getLocalPort();
        SSLContext c=SSLContext.getInstance("TLS"); c.init(null,null,null);
        show("CONTROL-before platform-default implicit", c.getSocketFactory().createSocket());
        show("CONTROL-before platform-default starttls", c.getSocketFactory().createSocket(new Socket("127.0.0.1",port),"127.0.0.1",port,true));
        TrustManagerFactory t=TrustManagerFactory.getInstance(TrustManagerFactory.getDefaultAlgorithm()); t.init((KeyStore)null);
        X509Certificate cert=((X509TrustManager)t.getTrustManagers()[0]).getAcceptedIssuers()[0];
        Class<?> ctx=Class.forName("android.content.Context");
        Object def=Class.forName("com.fsck.k9.mail.ssl.DefaultTrustedSocketFactory").getConstructor(ctx).newInstance(new Object[]{null});
        Object pin=Class.forName("com.zegoggles.smssync.mail.PinnedCertificateSocketFactory").getConstructor(ctx,String.class,X509Certificate.class).newInstance(null,"127.0.0.1",cert);
        for (Object f : new Object[]{def,pin}) { Method m=f.getClass().getMethod("createSocket",Socket.class,String.class,int.class,String.class);
            String n=f==def?"APP default-factory":"APP pinned-factory";
            for (boolean st : new boolean[]{false,true}) try { show(n+(st?" starttls":" implicit"), m.invoke(f, st?new Socket("127.0.0.1",port):null,"127.0.0.1",port,null)); }
              catch (InvocationTargetException e) { System.out.println(n+(st?" starttls":" implicit")+" ERROR "+e.getCause()); e.getCause().printStackTrace(System.out); } }
        show("CONTROL-after platform-default implicit", c.getSocketFactory().createSocket());
        System.exit(0);
    }
}
