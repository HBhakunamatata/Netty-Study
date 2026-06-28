package cloud.popples.nio.selector;

import cloud.popples.nio.bytebuffer.ByteBufferUtil;
import java.io.IOException;
import java.net.InetSocketAddress;
import java.nio.ByteBuffer;
import java.nio.channels.SelectionKey;
import java.nio.channels.Selector;
import java.nio.channels.ServerSocketChannel;
import java.nio.channels.SocketChannel;
import java.nio.charset.StandardCharsets;
import java.util.Iterator;
import lombok.extern.slf4j.Slf4j;

/**
 * @description:
 * @author: Mr.Han
 * @create: 2026-01-10 15:31
 */
@Slf4j
public class SelectorServer {

    private final static int BUFFER_SIZE = 10;

    private ServerSocketChannel serverSocketChannel;

    private Selector selector;

    public SelectorServer() throws IOException {
        // 1.开启selector
        selector = Selector.open();
        try {
            serverSocketChannel = ServerSocketChannel.open();
            serverSocketChannel.bind(new InetSocketAddress("127.0.0.1", 8080));
            serverSocketChannel.configureBlocking(false);
            // 2.将serverSocketChannel注册到selector，并设置selector监听accept事件
            SelectionKey sscKey = serverSocketChannel.register(selector, SelectionKey.OP_ACCEPT, null);
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
    }

    /**
     * select监听channel-key事件
     * 处理key事件，处理后手动删除key
     * @throws IOException
     */
    public void watch() throws IOException {
        // 3.select方法开启监听，如果无事件发生，线程阻塞；有时间发生，线程恢复运行
        selector.select();
        // 4.处理监听到的事件，即key
        Iterator<SelectionKey> iterator = selector.selectedKeys().iterator();
        while (iterator.hasNext()) {
            SelectionKey key = iterator.next();
            handleKey(key);
            // 重要：selectedKeys()集合不会减少只会添加
            iterator.remove();
        }
    }

    private void handleKey(SelectionKey key) throws IOException {
        if (key.isAcceptable()) {
            accept();
        } else if (key.isReadable()) {
            read(key);
        } else if (key.isWritable()) {
            SocketChannel socketChannel = (SocketChannel) (key.channel());
            ByteBuffer buffer = (ByteBuffer) key.attachment();
            socketChannel.write(buffer);
            // 如果发送所有数据，需要解除订阅可写事件
            if (!buffer.hasRemaining()) {
                key.interestOps(key.interestOps() - SelectionKey.OP_WRITE);
            }
        }
    }

    /**
     * 处理连接事件
     * 1. 获取客户端连接，将连接设置为非阻塞
     * 2. 注册到selector，为连接设置专属的bytebuffer附件，为新建立的连接添加read事件监听
     * @throws IOException
     */
    private void accept() throws IOException {
        // 建立连接后，代表事件已经被处理
        SocketChannel socketChannel = serverSocketChannel.accept();
        log.info("Got connect with channel : {}", socketChannel);
        socketChannel.configureBlocking(false);
        // 将SocketChannel注册到selector中，返回ChannelKey（管理员），并select（监听）可读事件
        ByteBuffer byteBuffer = getBuffer(BUFFER_SIZE);
        SelectionKey scKey = socketChannel.register(selector, SelectionKey.OP_READ, byteBuffer);

        // 测试：建立连接直接发送数据
        write(scKey, "aaaaaaaaaaaaaaaaaaaaaaaaaaa");
    }

    private ByteBuffer getBuffer(int size) {
        return ByteBuffer.allocate(size);
    }

    /**
     * 获取产生读事件的连接
     * 分析读到的内容情况
     * 1.客户端正常断开事件：
     * 2.客户端发送较短信息：
     * 3.客户端发送信息太长：需要扩容后重新读取
     * 4.客户端异常断开事件：
     * @param key
     * @throws IOException
     */
    private void read(SelectionKey key) throws IOException {
        try {
            SocketChannel socketChannel = (SocketChannel) (key.channel());
            ByteBuffer buffer = (ByteBuffer) key.attachment();
            int readLen = socketChannel.read(buffer);
            // 对于客户端正常断开，会发送一个读事件，长度为-1，所以需要单独删除监听key
            if (readLen == -1) {
                log.info("client has disconnect from {}", socketChannel);
                key.cancel();
            }
            if (readLen > 0) {
                log.info("before read content from channel {}", socketChannel);
                splitContent((ByteBuffer) key.attachment());
                log.info("after read content from channel {}", socketChannel);
            }
            if (buffer.position() == buffer.limit()) {
                resizeBuffer(buffer, key);
            }
        } catch (Exception e) {
            e.printStackTrace();
            // 由于key无法自动删除，客户端断开后需要手动删除selector中的监听key
            key.cancel();
        }
    }

    /**
     * 写内容到客户端
     * 如果没有全部发送完，暂存状态+订阅可写事件，等写事件捕获后再次处理
     * @param key
     * @param content
     * @throws IOException
     */
    private void write(SelectionKey key, String content) throws IOException {
        SocketChannel socketChannel = (SocketChannel) (key.channel());
        ByteBuffer buffer = (ByteBuffer) key.attachment();
        while (buffer.capacity() < content.getBytes(StandardCharsets.UTF_8).length) {
            resizeBuffer(buffer, key);
            buffer = (ByteBuffer) key.attachment();
        }
        buffer.put(StandardCharsets.UTF_8.encode(content));
        buffer.flip();
        socketChannel.write(buffer);

        // 由于一次发送无法发送所有数据，需要订阅可写事件 + 关联暂存没发送完的buffer，等待系统可写后再发送
        if (buffer.hasRemaining()) {
            key.interestOps(key.interestOps() + SelectionKey.OP_WRITE);
        }
    }

    private void resizeBuffer(ByteBuffer buffer, SelectionKey key) {
        buffer.flip();
        ByteBuffer newBuffer = ByteBuffer.allocate(buffer.capacity() * 2);
        newBuffer.put(buffer);
        key.attach(newBuffer);
    }

    private void splitContent(ByteBuffer buffer) {
        buffer.flip();
        for (int i = 0; i < buffer.limit(); i++) {
            if (buffer.get(i) == '\n') {
                int size = i - buffer.position() + 1;
                ByteBuffer newBuffer = ByteBuffer.allocate(size);
                for (int j = 0; j < size; j++) {
                    newBuffer.put(buffer.get());
                }
                ByteBufferUtil.debugAll(newBuffer);
            }
        }
        buffer.compact();
    }

    public static void main(String[] args) throws IOException {
        SelectorServer blockingServer = new SelectorServer();
        while (true) {
            blockingServer.watch();
        }
    }
}
