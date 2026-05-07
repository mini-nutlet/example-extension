package io.github.mininutlet.encoders;

import java.io.ByteArrayOutputStream;
import java.util.Base64;
import java.util.zip.GZIPOutputStream;

public class GzipEncoder implements PayloadEncoder {
    @Override
    public String name() { return "Gzip Encode"; }

    @Override
    public String encode(String input) throws Exception {
        ByteArrayOutputStream bos = new ByteArrayOutputStream();
        try (GZIPOutputStream gzip = new GZIPOutputStream(bos)) {
            gzip.write(input.getBytes());
        }
        return Base64.getEncoder().encodeToString(bos.toByteArray());
    }
}
