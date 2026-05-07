package io.github.mininutlet.encoders;

import java.util.Base64;

public class Base64Encoder implements PayloadEncoder {
    @Override
    public String name() { return "Base64 Encode"; }

    @Override
    public String encode(String input) throws Exception {
        return Base64.getEncoder().encodeToString(input.getBytes());
    }
}
