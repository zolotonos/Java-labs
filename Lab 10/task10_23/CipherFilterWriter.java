import java.io.FilterWriter;
import java.io.IOException;
import java.io.Writer;

public class CipherFilterWriter extends FilterWriter {
    private final int keyShift;

    public CipherFilterWriter(Writer out, char keyChar) {
        super(out);
        this.keyShift = keyChar;
    }

    @Override
    public void write(int c) throws IOException {
        super.write(c + keyShift);
    }

    @Override
    public void write(char[] cbuf, int off, int len) throws IOException {
        char[] shifted = new char[len];
        for (int i = 0; i < len; i++) {
            shifted[i] = (char) (cbuf[off + i] + keyShift);
        }
        super.write(shifted, 0, len);
    }

    @Override
    public void write(String str, int off, int len) throws IOException {
        write(str.substring(off, off + len).toCharArray(), 0, len);
    }
}