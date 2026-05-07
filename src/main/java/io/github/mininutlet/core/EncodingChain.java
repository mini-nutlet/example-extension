package io.github.mininutlet.core;

import io.github.mininutlet.encoders.PayloadEncoder;

import java.util.ArrayList;
import java.util.List;

public class EncodingChain {
    private final List<PayloadEncoder> encoders = new ArrayList<>();

    public void addEncoder(PayloadEncoder encoder) {
        encoders.add(encoder);
    }

    public void removeEncoder(PayloadEncoder encoder) {
        encoders.remove(encoder);
    }

    public List<PayloadEncoder> getEncoders() {
        return new ArrayList<>(encoders);
    }

    public void clear() {
        encoders.clear();
    }

    public String apply(String input) throws Exception {
        String result = input;
        for (PayloadEncoder encoder : encoders) {
            result = encoder.encode(result);
        }
        return result;
    }
}
