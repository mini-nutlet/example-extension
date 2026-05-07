package io.github.mininutlet.encoders;

public interface PayloadEncoder {
    String name();
    String encode(String input) throws Exception;
}
