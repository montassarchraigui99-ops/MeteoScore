package com.montassar.meteoscore.data;

/** Callback used for all asynchronous API operations. */
public interface ApiCallback<T> {
    void onSuccess(T result);

    void onError(String message);
}
