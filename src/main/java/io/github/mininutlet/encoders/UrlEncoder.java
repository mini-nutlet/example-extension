package io.github.mininutlet.encoders;

import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;

public class UrlEncoder implements PayloadEncoder {
    @Override
    public String name() { return "URL Encode"; }

    @Override
    public String encode(String input) throws Exception {
        return URLEncoder.encode(input, StandardCharsets.UTF_8);
    }
}
