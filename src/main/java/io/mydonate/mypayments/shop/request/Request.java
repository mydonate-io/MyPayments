package io.mydonate.mypayments.shop.request;

import lombok.Getter;

@Getter
public abstract class Request {

    protected final String url;

    public Request(String url) {
        this.url = url;
    }

}
