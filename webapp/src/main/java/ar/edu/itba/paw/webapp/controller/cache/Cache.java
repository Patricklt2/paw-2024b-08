package ar.edu.itba.paw.webapp.controller.cache;

import javax.ws.rs.core.CacheControl;

public class Cache extends CacheControl {
    public Cache week() {
        this.setMaxAge(604800);
        return this;
    }

    public Cache day() {
        this.setMaxAge(86400);
        return this;
    }

    public Cache hour() {
        this.setMaxAge(3600);
        return this;
    }

    public Cache minute() {
        this.setMaxAge(60);
        return this;
    }

    /*
    * Metadata are expected to change more often than the actual content, so we set a minimal cache time
    *
    * @see https://blog.nginx.org/blog/benefits-of-microcaching-nginx
    */
    public Cache metadata() {
        this.setMaxAge(3);
        return this;
    }

    /**
     * Similar to must-revalidate, but the response is immediately invalidated
     *
     * @see https://stackoverflow.com/questions/18148884/difference-between-no-cache-and-must-revalidate-for-cache-control
     */
    public Cache noCache() {
        this.setNoCache(true);
        return this;
    }

    /**
     * The response must not be stored in any cache
     */
    public Cache noStore() {
        this.setNoStore(true);
        return this;
    }

    /**
     * The response must be revalidated with the server after the specified max-age
     */
    public Cache mustRevalidate() {
        this.setMustRevalidate(true);
        return this;
    }

    public Cache privateCache() {
        this.setPrivate(true);
        return this;
    }
}
