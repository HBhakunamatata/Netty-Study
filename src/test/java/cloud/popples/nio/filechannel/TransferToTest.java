package cloud.popples.nio.filechannel;

import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.nio.channels.FileChannel;
import org.junit.Before;
import org.junit.Test;

/**
 * @description:
 * @author: Mr.Han
 * @create: 2026-01-10 12:57
 */

public class TransferToTest {

    String fromPath = "files" + File.separator + "filechannel" + File.separator + "from.dat";
    String toPath = "files" + File.separator + "filechannel" + File.separator + "to.dat";

    @Before
    public void setUp() throws Exception {
        deleteToFile();
    }

    private void deleteToFile() {
        File file = new File(toPath);
        file.delete();
    }

    @Test
    public void testTransferTo() {
        try (
            FileChannel from = new FileInputStream(fromPath).getChannel();
            FileChannel to = new FileOutputStream(toPath).getChannel();
        ) {
            long left = from.size();
            while (left > 0) {
                left -= from.transferTo(from.size() - left, left, to);
            }

        } catch (IOException e) {
        }
    }

}
