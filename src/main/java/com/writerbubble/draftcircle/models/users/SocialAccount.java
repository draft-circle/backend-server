package com.writerbubble.draftcircle.models.users;

import jakarta.persistence.Column;
import jakarta.persistence.Embeddable;
import jakarta.validation.constraints.Pattern;

@Embeddable
public class SocialAccount {
    @Column(name = "twitter_handle")
    private String twitterHandle;

    @Column(name = "instagram_handle")
    private String instagramHandle;

    @Column(name = "tumblr_handle")
    private String tumblrHandle;

    @Column(name = "ao3_username")
    private String ao3Username;

    @Pattern(
        regexp = "^(https?://)?([\\w-]+\\.)+[\\w-]+(:\\d+)?(/\\S*)?$",
        message = "Website must be a valid URL"
    )
    @Column(name = "website_url")
    private String websiteUrl;

    // Constructors
    public SocialAccount() {}


    private String formatHandle(String baseUrl, String handle) {
        if (handle == null || handle.isBlank()) return null;
        return baseUrl + handle.replaceAll("^@", ""); // remove '@' if user types it
    }

    // Getters and Setters
    public String getTwitterHandle() { return twitterHandle; }
    public void setTwitterHandle(String twitterHandle) { this.twitterHandle = formatHandle("https://twitter.com/", twitterHandle); }

    public String getInstagramHandle() { return instagramHandle; }
    public void setInstagramHandle(String instagramHandle) { this.instagramHandle = formatHandle("https://instagram.com/", instagramHandle); }

    public String getTumblrHandle() { return tumblrHandle; }
    public void setTumblrHandle(String tumblrHandle) { this.tumblrHandle = formatHandle("https://tumblr.com/", tumblrHandle); }

    public String getAo3Username() { return ao3Username; }
    public void setAo3Username(String ao3Username) { this.ao3Username = formatHandle("https://archiveofourown.org/users/", ao3Username); }

    public String getWebsiteUrl() { return websiteUrl; }
    public void setWebsiteUrl(String websiteUrl) { this.websiteUrl = websiteUrl; }
}
