package com.elice.ai_zy.global.openai;

import org.springframework.ai.model.ApiKey;
import org.springframework.beans.factory.annotation.Value;

public class ApiKeyImpl implements ApiKey {

    private final String value;

    public ApiKeyImpl(String value){
        this.value = value;
    }

    @Override
    public String getValue() {
        return this.value;
    }
}
