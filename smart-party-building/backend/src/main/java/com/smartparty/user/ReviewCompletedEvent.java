package com.smartparty.user;

import org.springframework.context.ApplicationEvent;

public class ReviewCompletedEvent extends ApplicationEvent {
    private final ProfileModificationApplication application;

    public ReviewCompletedEvent(Object source, ProfileModificationApplication application) {
        super(source);
        this.application = application;
    }

    public ProfileModificationApplication getApplication() {
        return application;
    }
}
