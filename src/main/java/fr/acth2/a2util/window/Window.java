package fr.acth2.a2util.window;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

@Retention(RetentionPolicy.RUNTIME)
@Target(ElementType.TYPE)
public @interface Window {
    String name() default "";
    int width() default -1;
    int height() default -1;
    WindowType type() default WindowType.NORMAL;
}