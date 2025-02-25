package com.elice.ai_zy.ai.command;

import com.elice.ai_zy.ai.entity.AIChat;
import org.springframework.stereotype.Component;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

@Target(ElementType.TYPE)
@Retention(RetentionPolicy.RUNTIME)
@Component
public @interface AICommand {
    AIChat.Action value();
}