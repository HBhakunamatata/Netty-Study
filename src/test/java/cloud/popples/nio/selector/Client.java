package cloud.popples.nio.selector;

import cloud.popples.nio.bytebuffer.ByteBufferUtil;
import java.io.IOException;
import java.net.InetSocketAddress;
import java.nio.ByteBuffer;
import java.nio.channels.SocketChannel;
import java.nio.charset.StandardCharsets;
import lombok.extern.slf4j.Slf4j;

/**
 * @description:
 * @author: Mr.Han
 * @create: 2026-01-10 16:30
 */
@Slf4j
public class Client {

    private SocketChannel socketChannel;

    public Client(int port) throws IOException {
        socketChannel = SocketChannel.open(new InetSocketAddress("localhost", port));
    }

    public void send(String msg) throws IOException {
        socketChannel.write(StandardCharsets.UTF_8.encode(msg));
    }

    public void receive() throws IOException {
        ByteBuffer buffer = ByteBuffer.allocate(30);
        socketChannel.read(buffer);
        ByteBufferUtil.debugAll(buffer);
        buffer.flip();
        log.info("{}", StandardCharsets.UTF_8.decode(buffer).toString());
    }

    public void close() throws IOException {
        socketChannel.close();
    }

    public static void main(String[] args) throws IOException {
        Client client = new Client(8080);
        client.receive();
        client.send("Hello\nHello\nWorld");
        client.send("fwefweg\n");
        System.out.println();
        client.close();
    }

}
