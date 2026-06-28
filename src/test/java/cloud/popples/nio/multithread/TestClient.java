package cloud.popples.nio.multithread;

import java.io.IOException;
import java.net.InetSocketAddress;
import java.nio.channels.SocketChannel;
import java.nio.charset.StandardCharsets;

/**
 * @description:
 * @author: Mr.Han
 * @create: 2026-01-13 20:14
 */

public class TestClient {

    public static void main(String[] args) throws IOException {
        SocketChannel socketChannel = SocketChannel.open(new InetSocketAddress("127.0.0.1", 8080));
        socketChannel.write(StandardCharsets.UTF_8.encode("jifiisf\n"));
//        Scanner scanner = new Scanner(System.in);
//        String next = scanner.next();
//        System.out.println(next);
        socketChannel.close();
    }

}
